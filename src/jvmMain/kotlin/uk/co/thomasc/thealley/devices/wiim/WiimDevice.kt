package uk.co.thomasc.thealley.devices.wiim

import io.ktor.client.request.get
import io.ktor.http.URLBuilder
import io.ktor.http.encodedPath
import io.ktor.http.isSuccess
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.decodeFromString
import mu.KLogging
import nl.adaptivity.xmlutil.XmlException
import nl.adaptivity.xmlutil.serialization.XML
import uk.co.thomasc.thealley.alleyJson
import uk.co.thomasc.thealley.devices.AlleyDevice
import uk.co.thomasc.thealley.devices.AlleyEventBusShim
import uk.co.thomasc.thealley.devices.IStateUpdater
import uk.co.thomasc.thealley.devices.state.wiim.WiimState
import uk.co.thomasc.thealley.devices.system.IAlleyEvent
import uk.co.thomasc.thealley.devices.system.mqtt.MqttMessageEvent
import uk.co.thomasc.thealley.devices.types.WiimConfig
import uk.co.thomasc.thealley.insecureClient

@Serializable
data class UpnpUpdate(
    val host: String,
    val name: String,
    val model: String,
    @SerialName("LastChange")
    val lastChange: String
)

class WiimDevice(id: Int, config: WiimConfig, state: WiimState, stateStore: IStateUpdater<WiimState>) :
    AlleyDevice<WiimDevice, WiimConfig, WiimState>(id, config, state, stateStore) {

    override suspend fun init(bus: AlleyEventBusShim) {
        bus.handle<MqttMessageEvent> { ev ->
            val parts = ev.topic.split('/')

            if (parts.size < 3 || parts[0] != "upnp" || parts[2] != "urn:upnp-org:serviceId:AVTransport") return@handle
            val uuid = parts[1].lowercase().removePrefix("uuid:")
            if (uuid != config.deviceId) return@handle
            val type = parts[2]

            val msg = alleyJson.decodeFromString<UpnpUpdate>(ev.payload)

            try {
                val change = xml.decodeFromString<UpnpEvent>(msg.lastChange)
                val newState = change.instance.transportState?.value ?: state.state
                val newInput = change.instance.playbackStorageMedium?.value ?: state.input

                val hasMetadata = change.instance.currentTrackMetaData?.value != null
                val metadata = change.instance.currentTrackMetaData?.value?.let {
                    xml.decodeFromString<TrackMetaData>(it)
                }
                val artist = if (hasMetadata) metadata?.item?.artist else state.artist
                val track = if (hasMetadata) metadata?.item?.title else state.track

                updateState(state.copy(state = newState, input = newInput, artist = artist, track = track, host = msg.host))

                bus.emit(WiimEvent(uuid, msg.name, newState, newInput))
            } catch (e: SerializationException) {
                logger.error(e) { "[$type] ${msg.lastChange}" }
            } catch (e: XmlException) {
                logger.error(e) { "[$type] ${msg.lastChange}" }
            }
        }
    }

    suspend fun preset(id: Int) = apiReq("MCUKeyShortClick:$id")
    suspend fun setVolume(volume: Int) = apiReq("setPlayerCmd:vol:$volume")
    suspend fun setInput(source: PlaybackStorageMedium) = apiReq("setPlayerCmd:switchmode:$source")

    private suspend fun apiReq(cmd: String) =
        state.host != null &&
            insecureClient.get(
                URLBuilder("https://${state.host}").apply {
                    port = protocol.defaultPort
                    encodedPath = "/httpapi.asp?command=$cmd"
                }.build()
            ).status.isSuccess()

    companion object : KLogging() {
        val xml = XML.v1 { policy { ignoreUnknownChildren() } }
    }
}

data class WiimEvent(val uuid: String, val name: String, val state: TransportState, val input: PlaybackStorageMedium) : IAlleyEvent
