package com.exanthiax.ecobattlepass.passes.ui

import com.exanthiax.ecobattlepass.passes.model.TierType
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.cache.EcoCache
import java.time.Duration
import java.util.UUID

/** Tier menu items per player, tier and track, kept for `gui-cache-ttl` milliseconds. */
class TierItemCache(private val plugin: EcoPlugin) {
    private val cache by lazy {
        EcoCache.builder<Triple<UUID, Int, TierType?>, ItemStack>()
            .expireAfterWrite(Duration.ofMillis(plugin.configYml.getInt("gui-cache-ttl").toLong()))
            .build()
    }

    fun get(player: UUID, level: Int, track: TierType?, build: () -> ItemStack): ItemStack =
        cache.get(Triple(player, level, track)) { build() }

    /** Drops one tier's items on every track. */
    fun invalidate(player: UUID, level: Int) {
        cache.invalidate(Triple(player, level, null))
        cache.invalidate(Triple(player, level, TierType.FREE))
        cache.invalidate(Triple(player, level, TierType.PREMIUM))
    }

    fun invalidateAll() {
        cache.invalidateAll()
    }
}
