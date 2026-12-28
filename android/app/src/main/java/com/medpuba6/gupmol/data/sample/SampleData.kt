package com.medpuba6.gupmol.data.sample

import com.medpuba6.gupmol.R

data class RuleCard(
    val titleRes: Int,
    val bodyRes: Int,
    val iconRes: Int,
    val spriteRes: Int
)

object SampleData {

    val ruleCards: List<RuleCard> = listOf(
        RuleCard(
            titleRes = R.string.rules_rails_title,
            bodyRes = R.string.rules_rails_body,
            iconRes = R.drawable.ic_lane_left,
            spriteRes = R.drawable.sprite_1
        ),
        RuleCard(
            titleRes = R.string.rules_flags_title,
            bodyRes = R.string.rules_flags_body,
            iconRes = R.drawable.ic_rules,
            spriteRes = R.drawable.sprite_2
        ),
        RuleCard(
            titleRes = R.string.rules_dash_title,
            bodyRes = R.string.rules_dash_body,
            iconRes = R.drawable.ic_lane_right,
            spriteRes = R.drawable.sprite_5
        ),
        RuleCard(
            titleRes = R.string.rules_feathers_title,
            bodyRes = R.string.rules_feathers_body,
            iconRes = R.drawable.ic_refresh,
            spriteRes = R.drawable.sprite_3
        )
    )
}
