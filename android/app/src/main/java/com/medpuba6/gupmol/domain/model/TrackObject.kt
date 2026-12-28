package com.medpuba6.gupmol.domain.model

enum class ObjectKind {
    FLAG,
    BARRIER,
    GATE,
    DASH_CELL,
    BEACON
}

data class TrackObject(
    val id: Int,
    val kind: ObjectKind,
    val distanceDp: Float,
    val lane: Lane?,
    val clusterSize: Int = 1
)

data class SprintSchedule(
    val seed: Long,
    val objects: List<TrackObject>,
    val fromFallback: Boolean
)
