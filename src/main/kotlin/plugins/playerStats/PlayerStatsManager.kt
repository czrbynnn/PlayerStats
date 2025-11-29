package plugins.playerStats

import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import kotlin.collections.forEach

data class PStats(
    var joinCount: Int = 0,
    var firstJoin: Long = 0L,
    var lastJoin: Long = 0L,
    var totalPlaytime: Long = 0L,

    var blocksBroken: Int = 0,
    var blocksPlaced: Int = 0,
    var mobsKilled: Int = 0,
    var deaths: Int = 0,

    var commandsUsed: Int = 0,
    var distanceWalked: Double = 0.0,
)

class PlayerStatsManager(private val plugin: JavaPlugin) {

    private val statsCache = ConcurrentHashMap<UUID, PStats>()
    private val dataFolder = File(plugin.dataFolder, "playerstats")

    init {
        if (!dataFolder.exists()) dataFolder.mkdirs()
    }

    fun loadAllStatsAsync() {
        plugin.server.scheduler.runTaskAsynchronously(plugin, Runnable {
            dataFolder.listFiles()?.forEach { file ->
                val uuid = try {
                    UUID.fromString(file.nameWithoutExtension)
                } catch (ex: IllegalArgumentException) {
                    plugin.logger.warning("Invalid player stats file name: ${file.name}")
                    return@forEach
                }
                val stats = loadStatsFromFile(file)
                if (stats != null) statsCache[uuid] = stats
            }
            plugin.logger.info("Loaded stats for ${statsCache.size} players")
        })
    }

    private fun loadStatsFromFile(file: File): PStats? {
        return try {
            val config = YamlConfiguration.loadConfiguration(file)
            PStats(
                joinCount = config.getInt("joinCount", 0),
                firstJoin = config.getLong("firstJoin", 0L),
                lastJoin = config.getLong("lastJoin", 0L),
                totalPlaytime = config.getLong("totalPlaytime", 0L),

                blocksBroken = config.getInt("blocksBroken", 0),
                blocksPlaced = config.getInt("blocksPlaced", 0),
                mobsKilled = config.getInt("mobsKilled", 0),
                deaths = config.getInt("deaths", 0),
                commandsUsed = config.getInt("commandsUsed", 0),
                distanceWalked = config.getDouble("distanceWalked", 0.0)
            )
        } catch (ex: Exception) {
            plugin.logger.warning("Failed to load stats from ${file.name}")
            null
        }
    }

    fun getStats(uuid: UUID): PStats {
        return statsCache.computeIfAbsent(uuid) { PStats() }
    }

    fun saveStatsAsync(uuid: UUID) {
        val stats = statsCache[uuid] ?: return
        plugin.server.scheduler.runTaskAsynchronously(plugin, Runnable {
            {
                saveStatsToFile(uuid, stats)
            }
        })
    }

    fun saveStatsToFile(uuid: UUID, stats: PStats) {
        synchronized(stats) {
            try {
                val file = File(dataFolder, "$uuid.yml")
                val config = YamlConfiguration()
                config["joinCount"] = stats.joinCount
                config["firstJoin"] = stats.firstJoin
                config["lastJoin"] = stats.lastJoin
                config["totalPlaytime"] = stats.totalPlaytime

                config["blocksBroken"] = stats.blocksBroken
                config["blocksPlaced"] = stats.blocksPlaced
                config["mobsKilled"] = stats.mobsKilled
                config["deaths"] = stats.deaths
                config["commandsUsed"] = stats.commandsUsed
                config["distanceWalked"] = stats.distanceWalked

                config.save(file)
            } catch (ex: Exception) {
                plugin.logger.warning("Failed to save stats for $uuid: ${ex.message}")
            }
        }
    }

    fun saveAllStatsSync() {
        statsCache.forEach { (uuid, stats) ->
            saveStatsToFile(uuid, stats)
        }
    }

}