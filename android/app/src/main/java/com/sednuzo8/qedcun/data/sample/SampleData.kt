package com.sednuzo8.qedcun.data.sample

import com.sednuzo8.qedcun.R

object SampleData {

    val chamberNames: List<Int> = listOf(
        R.string.chamber_mirror_hall,
        R.string.chamber_velvet_stair,
        R.string.chamber_candle_vault,
        R.string.chamber_wax_chapel,
        R.string.chamber_amber_cellar,
        R.string.chamber_ivory_landing,
        R.string.chamber_crimson_salon,
        R.string.chamber_brass_rotunda,
        R.string.chamber_lacquer_wing,
        R.string.chamber_mask_antechamber,
        R.string.chamber_silver_alcove,
        R.string.chamber_throne_approach
    )

    val courtQuips: List<Int> = listOf(
        R.string.quip_remember,
        R.string.quip_map,
        R.string.quip_walls,
        R.string.quip_bells
    )

    val ruleLines: List<Int> = listOf(
        R.string.rule_one,
        R.string.rule_two,
        R.string.rule_three,
        R.string.rule_four,
        R.string.rule_five,
        R.string.rule_six,
        R.string.rule_seven,
        R.string.rule_eight
    )

    fun chamberNameFor(floor: Int): Int =
        chamberNames[(floor - 1).coerceAtLeast(0) % chamberNames.size]

    fun quipFor(seed: Int): Int {
        val index = (seed % courtQuips.size + courtQuips.size) % courtQuips.size
        return courtQuips[index]
    }
}
