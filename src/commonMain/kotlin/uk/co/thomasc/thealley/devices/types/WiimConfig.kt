package uk.co.thomasc.thealley.devices.types

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import uk.co.thomasc.thealley.devices.IConfigEditable
import uk.co.thomasc.thealley.devices.SimpleConfigEditable
import uk.co.thomasc.thealley.devices.fieldEditor
import uk.co.thomasc.thealley.devices.state.wiim.WiimState

@Serializable
@SerialName("WiiM")
data class WiimConfig(
    override val name: String,
    val deviceId: String
) : IAlleyConfig<WiimState>,
    IAlleyRelayConfig,
    IConfigEditable<WiimConfig> by SimpleConfigEditable(
        listOf(
            WiimConfig::name.fieldEditor("Name") { c, n -> c.copy(name = n) },
            WiimConfig::deviceId.fieldEditor("Device ID") { c, n -> c.copy(deviceId = n) }
        )
    ) {
    override val defaultState = WiimState()
    override val stateSerializer = WiimState.serializer()
}
