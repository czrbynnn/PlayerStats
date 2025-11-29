package plugins.playerStats

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.event.entity.EntityDeathEvent
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerCommandPreprocessEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID
import kotlin.math.sqrt

class UniversalListener(
    private val plugin: PlayerStats,
    private val statsManager: PlayerStatsManager
) : Listener {

    private val joinTimes = mutableMapOf<UUID, Long>()
    private val lastLocations = mutableMapOf<UUID, Pair<Double, Double>>()

    @EventHandler
    fun onPlayerJoin(event: PlayerJoinEvent) {
        val player = event.player
        val uuid = player.uniqueId
        val now = System.currentTimeMillis()

        val stats = statsManager.getStats(uuid)

        if (stats.firstJoin == 0L) {
            stats.firstJoin = now
        }
        stats.joinCount += 1
        stats.lastJoin = now

        joinTimes[uuid] = now
        lastLocations[uuid] = player.location.x to player.location.z

        statsManager.saveStatsAsync(uuid)
    }

    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {
        val player = event.player
        val uuid = player.uniqueId
        val now = System.currentTimeMillis()

        val joinTime = joinTimes.remove(uuid) ?: now
        val sessionPlaytime = now - joinTime

        val stats = statsManager.getStats(uuid)
        stats.totalPlaytime += sessionPlaytime

        joinTimes.remove(uuid)
        lastLocations.remove(uuid)

        statsManager.saveStatsAsync(uuid)
    }

    @EventHandler
    fun onBlockBreak(event: BlockBreakEvent) {
        val uuid = event.player.uniqueId
        val stats = statsManager.getStats(uuid)
        stats.blocksBroken += 1
    }

    @EventHandler
    fun onBlockPlace(event: BlockPlaceEvent) {
        val uuid = event.player.uniqueId
        val stats = statsManager.getStats(uuid)
        stats.blocksPlaced += 1
    }

    @EventHandler
    fun onEntityDeath(event: EntityDeathEvent) {
        val killer = event.entity.killer ?: return
        val uuid = killer.uniqueId
        val stats = statsManager.getStats(uuid)
        stats.mobsKilled += 1
    }

    @EventHandler
    fun onPlayerDeath(event: PlayerDeathEvent) {
        val player = event.entity
        val uuid = player.uniqueId
        val stats = statsManager.getStats(uuid)
        stats.deaths += 1
    }

    @EventHandler
    fun onPlayerCommandPreprocess(event: PlayerCommandPreprocessEvent) {
        val uuid = event.player.uniqueId
        val stats = statsManager.getStats(uuid)
        stats.commandsUsed += 1
    }

    @EventHandler
    fun onPlayerMove(event: PlayerMoveEvent) {
        val player = event.player
        val uuid = player.uniqueId

        val from = event.from
        val to = event.to ?: return

        val dx = to.x - from.x
        val dz = to.z - from.z
        val distance = sqrt(dx * dx + dz * dz)

        if (distance < 0.01) return

        val stats = statsManager.getStats(uuid)
        stats.distanceWalked += distance
    }

}