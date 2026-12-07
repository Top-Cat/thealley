package uk.co.thomasc.thealley.devices.wiim

import kotlinx.serialization.SerialName

enum class TransportState {
    STOPPED,
    PLAYING,
    PAUSED_PLAYBACK,
    TRANSITIONING,
    NO_MEDIA_PRESENT,
    PAUSED_RECORDING,
    RECORDING
}

enum class PlaybackStorageMedium {
    NONE,
    UNKNOWN,
    OPTICAL,
    RCA,
    PHONO,
    COAXIAL,
    HDMI,
    TIDAL_CONNECT,
    BLUETOOTH,
    CAST,
    SPOTIFY,

    @SerialName("LINE-IN")
    LINE_IN,

    @SerialName("RADIO-NETWORK")
    RADIO_NETWORK
}
