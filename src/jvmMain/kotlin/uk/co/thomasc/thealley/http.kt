package uk.co.thomasc.thealley

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngineConfig
import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.apache.Apache
import io.ktor.client.engine.apache.ApacheEngineConfig
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.http.HttpStatusCode
import io.ktor.http.auth.HttpAuthHeader
import io.ktor.serialization.kotlinx.KotlinxWebsocketSerializationConverter
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.call
import io.ktor.server.auth.parseAuthorizationHeader
import io.ktor.server.response.respond
import io.ktor.util.pipeline.PipelineContext
import org.apache.http.conn.ssl.NoopHostnameVerifier
import uk.co.thomasc.thealley.oauth.AlleyTokenStore
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.X509TrustManager

private fun <T : HttpClientEngineConfig> setupClient(factory: HttpClientEngineFactory<T>, block: HttpClientConfig<T>.() -> Unit = {}) = HttpClient(factory) {
    install(HttpTimeout)
    install(ContentNegotiation) {
        json(alleyJson)
    }

    block()
}

private fun setupClient(block: HttpClientConfig<ApacheEngineConfig>.() -> Unit = {}) =
    setupClient(Apache) {
        engine {
            customizeClient {
                setMaxConnTotal(100)
                setMaxConnPerRoute(20)
            }
        }

        block()
    }

suspend fun PipelineContext<Unit, ApplicationCall>.checkOauth(alleyTokenStore: AlleyTokenStore, block: suspend (String) -> Unit) {
    val authHeader = call.request.parseAuthorizationHeader()
    if (authHeader is HttpAuthHeader.Single) {
        val token = alleyTokenStore.accessToken(authHeader.blob)

        when (token?.expired()) {
            true -> alleyTokenStore.revokeAccessToken(token.accessToken).let { null }
            false -> block(token.identity?.username ?: "").let { true }
            null -> null
        }
    } else {
        null
    } ?: call.respond(HttpStatusCode.Unauthorized, "Unauthorized")
}

val client = setupClient()
val websocketClient = setupClient(CIO) {
    install(WebSockets) {
        contentConverter = KotlinxWebsocketSerializationConverter(alleyJson)
        pingInterval = 20_000
    }
}

val trustAll = object : X509TrustManager {
    override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
    override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()
}

val insecureClient = setupClient {
    engine {
        sslContext = SSLContext.getInstance("TLS").apply { init(null, arrayOf(trustAll), null) }
        customizeClient { setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE) }
    }
}
