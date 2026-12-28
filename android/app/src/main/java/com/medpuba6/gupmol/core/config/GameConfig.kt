package com.medpuba6.gupmol.core.config

object GameConfig {

    const val LOADER_DURATION_MS = 8000L

    const val TICK_MS = 16L
    const val PUBLISH_INTERVAL_MS = 33L

    const val SPRINT_DURATION_MS = 45000L
    const val READY_MS = 1200L
    const val END_TUMBLE_MS = 800L
    const val END_FLASH_MS = 600L

    const val START_SPEED_STEADY_DP_S = 520f
    const val START_SPEED_SWIFT_DP_S = 640f
    const val MAX_SPEED_DP_S = 1000f

    const val LANE_SWITCH_MS = 160L
    const val REACTION_MARGIN_MS = 260L
    const val HIT_LENGTH_DP = 88f

    const val DASH_MS = 420L
    const val DASH_SPEED_MULT = 1.9f
    const val PERFECT_WINDOW_DP = 340f

    const val STUN_MS = 1200L
    const val BANNER_MS = 620L
    const val HINT_START_MS = 7000L
    const val HINT_REPEAT_MS = 3000L

    const val START_FEATHERS = 3
    const val START_DASH_CHARGES = 1
    const val MAX_DASH_CHARGES = 2
    const val FLAGS_PER_CHARGE = 5
    const val LAST_FEATHER_GRACE_MS = 26000L

    const val FLAG_SPACING_DP = 820f
    const val BARRIER_SPACING_DP = 640f
    const val FORK_SPACING_DP = 2600f
    const val FORK_CLUSTER_GAP_DP = 210f

    const val GATE_ONE_MS = 14000L
    const val GATE_TWO_MS = 26000L
    const val GATE_THREE_MS = 38000L
    const val GATE_JITTER_MS = 1000L

    const val FLAG_POINTS = 10
    const val PERFECT_DASH_POINTS = 50
    const val PLAIN_DASH_POINTS = 20
    const val BANKED_DASH_POINTS = 25
    const val DISTANCE_DP_PER_POINT = 20f
    const val MAX_MULTIPLIER = 6
    const val STREAK_PER_STEP = 3

    const val GENERATION_ATTEMPTS = 20

    const val TRACK_PAD_DP = 8
    const val TRACK_BORDER_DP = 2
    const val TRACK_MAX_WIDTH_DP = 352
    const val BIRD_REST_FRACTION = 0.68f
}
