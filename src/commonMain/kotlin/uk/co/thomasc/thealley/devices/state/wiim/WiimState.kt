package uk.co.thomasc.thealley.devices.state.wiim

import kotlinx.serialization.Serializable
import uk.co.thomasc.thealley.devices.state.IAlleyState
import uk.co.thomasc.thealley.devices.wiim.PlaybackStorageMedium
import uk.co.thomasc.thealley.devices.wiim.TransportState

@Serializable
data class WiimState(
    val state: TransportState = TransportState.STOPPED,
    val input: PlaybackStorageMedium = PlaybackStorageMedium.NONE,
    val track: String? = null,
    val artist: String? = null,
    val host: String? = null
) : IAlleyState
