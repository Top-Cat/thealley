package uk.co.thomasc.thealley.devices.system.conditional.actions

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Wiim")
data class WiimConditionAction(
    val deviceId: Int,
    val preset: Int? = null
) : IConditionAction
