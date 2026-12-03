package com.exanthiax.ecobattlepass.display

import wiki.ecohub.config.Config

private val CLICK_KEYS = listOf("left-click", "right-click", "shift-left-click", "shift-right-click")

/** The `custom-slots` under [path], with [format] applied to their item, name, lore and click actions. */
fun customSlots(config: Config, path: String, format: (String) -> String): List<Config> =
    config.getSubsections(path).map { slot ->
        slot.clone().apply {
            this["item"] = format(getString("item"))
            if (has("name")) {
                this["name"] = format(getString("name"))
            }
            this["lore"] = getStrings("lore").map(format)
            for (click in CLICK_KEYS.filter { has(it) }) {
                this[click] = getStrings(click).map(format)
            }
        }
    }
