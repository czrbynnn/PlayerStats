package plugins.playerStats

import org.bukkit.plugin.java.JavaPlugin

class PlayerStats : JavaPlugin() {

    lateinit var statsManager : PlayerStatsManager

    override fun onEnable() {
        saveDefaultConfig()
        statsManager = PlayerStatsManager(this)
        statsManager.loadAllStatsAsync()

        server.pluginManager.registerEvents(UniversalListener(this, statsManager), this)

        getCommand("stats")?.setExecutor(StatsCommandExecutor(statsManager))

        logger.info("[PlayerStats] Enabled.")
    }

    override fun onDisable() {
        statsManager.saveAllStatsSync()
        logger.info("[PlayerStats] Disabled.")
    }
}
