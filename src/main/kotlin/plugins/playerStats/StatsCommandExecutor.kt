package plugins.playerStats

import org.bukkit.Bukkit
import org.bukkit.ChatColor
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class StatsCommandExecutor(private val statsManager: PlayerStatsManager) : CommandExecutor {

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        val target: Player? = when {
            args.isEmpty() && sender is Player -> sender
            args.isNotEmpty() -> Bukkit.getPlayer(args[0])
            else -> null
        }

        if (target == null) {
            sender.sendMessage("${ChatColor.RED}Player not found.")
            return true
        }

        if (target != sender && !sender.hasPermission("playerstatstracker.view.others")) {
            sender.sendMessage("${ChatColor.RED}You don't have permission to view other players' stats.")
            return true
        }

        val uuid = target.uniqueId
        val stats = statsManager.getStats(uuid)

        sender.sendMessage("${ChatColor.GOLD}=== Stats for ${target.name} ===")
        sender.sendMessage("Joins: ${stats.joinCount}")
        sender.sendMessage("First Join: ${formatTimestamp(stats.firstJoin)}")
        sender.sendMessage("Last Join: ${formatTimestamp(stats.lastJoin)}")
        sender.sendMessage("Total Playtime: ${formatPlaytime(stats.totalPlaytime)}")

        sender.sendMessage("Blocks Broken: ${stats.blocksBroken}")
        sender.sendMessage("Blocks Placed: ${stats.blocksPlaced}")
        sender.sendMessage("Mobs Killed: ${stats.mobsKilled}")
        sender.sendMessage("Deaths: ${stats.deaths}")
        sender.sendMessage("Commands Used: ${stats.commandsUsed}")
        sender.sendMessage("Distance Walked: ${"%.2f".format(stats.distanceWalked)} blocks")

        return true
    }

    private fun formatTimestamp(millis: Long): String {
        if (millis == 0L) return "Never"
        return java.text.SimpleDateFormat.getDateTimeInstance().format(java.util.Date(millis))
    }

    private fun formatPlaytime(millis: Long): String {
        val seconds = millis / 1000
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return "${hours}h ${minutes}m ${secs}s"
    }
}
