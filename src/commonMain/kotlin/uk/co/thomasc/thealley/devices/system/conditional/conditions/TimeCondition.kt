package uk.co.thomasc.thealley.devices.system.conditional.conditions

import kotlinx.datetime.LocalTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("Time")
data class TimeCondition(
    val from: LocalTime,
    val to: LocalTime,
    val timezone: String? = null,
    val days: List<Boolean> = emptyList()
) : ICondition
