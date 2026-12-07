package uk.co.thomasc.thealley.devices.wiim

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import nl.adaptivity.xmlutil.serialization.XmlElement
import nl.adaptivity.xmlutil.serialization.XmlSerialName

@Serializable
@XmlSerialName("Event", "urn:schemas-upnp-org:metadata-1-0/AVT/", "")
data class UpnpEvent(
    @XmlSerialName("InstanceID")
    val instance: InstanceId
)

@Serializable
data class InstanceId(
    @XmlSerialName("TransportState")
    val transportState: ValueElement<TransportState>? = null,
    @XmlSerialName("NumberOfTracks")
    val numberOfTracks: ValueElement<Int>? = null,
    @XmlSerialName("CurrentTrack")
    val currentTrack: ValueElement<Int>? = null,
    @XmlSerialName("PlaybackStorageMedium")
    val playbackStorageMedium: ValueElement<PlaybackStorageMedium>? = null,
    @XmlSerialName("TrackSource")
    val trackSource: ValueElement<String>? = null,
    @XmlSerialName("CurrentTrackMetaData")
    val currentTrackMetaData: ValueElement<String>? = null,
    @XmlSerialName("AVTransportURIMetaData")
    val aVTransportURIMetaData: ValueElement<String>? = null
)

@Serializable
data class ValueElement<T>(
    @SerialName("val")
    @XmlElement(false)
    val value: T
)

@Serializable
@XmlSerialName("DIDL-Lite", "urn:schemas-upnp-org:metadata-1-0/DIDL-Lite/", "")
data class TrackMetaData(
    @XmlSerialName("item")
    val item: TrackMetaDataItem
)

@Serializable
data class TrackMetaDataItem(
    @XmlSerialName("id", SONG, "song") @XmlElement(true)
    val id: String,
    @XmlSerialName("subid", SONG, "song") @XmlElement(true)
    val subId: String? = null,
    @XmlSerialName("skiplimit", SONG, "song") @XmlElement(true)
    val skipLimit: Int? = null,
    @XmlSerialName("guibehavior", SONG, "song") @XmlElement(true)
    val guiBehavior: String? = null,
    @XmlSerialName("rate_hz", SONG, "song") @XmlElement(true)
    val sampleRate: Int? = null,
    @XmlSerialName("format_s", SONG, "song") @XmlElement(true)
    val format: String? = null,
    @XmlSerialName("bitrate", SONG, "song") @XmlElement(true)
    val bitrate: Int? = null,
    @XmlSerialName("actualQuality", SONG, "song") @XmlElement(true)
    val quality: String? = null,
    @XmlSerialName("isLive", SONG, "song") @XmlElement(true)
    val live: Boolean? = null,
    @XmlSerialName("title", DC, "dc") @XmlElement(true)
    val title: String,
    @XmlSerialName("subtitle", DC, "dc") @XmlElement(true)
    val subtitle: String? = null,
    @XmlSerialName("artist", UPNP, "upnp") @XmlElement(true)
    val artist: String,
    @XmlSerialName("album", UPNP, "upnp") @XmlElement(true)
    val album: String? = null,
    @XmlSerialName("albumArtURI", UPNP, "upnp") @XmlElement(true)
    val albumArtURI: String
) {
    companion object {
        private const val SONG = "www.wiimu.com/song/"
        private const val UPNP = "urn:schemas-upnp-org:metadata-1-0/upnp/"
        private const val DC = "http://purl.org/dc/elements/1.1/"
    }
}

@Serializable
data class GuiBehaviour(
    val loop: Behaviour,
    val next: Behaviour,
    val prev: Behaviour,
    val queue: Behaviour,
    val seek: Behaviour,
    val shuffle: Behaviour
)

@Serializable
data class Behaviour(
    val enabled: Boolean
)
