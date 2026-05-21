package top.mc506lw.rebar.jade2rebar

import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class Jade2RebarCommand : CommandExecutor {
    
    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (args.isEmpty()) {
            sendHelp(sender)
            return true
        }
        
        when (args[0].lowercase()) {
            "reload" -> handleReload(sender)
            "status" -> handleStatus(sender)
            "detect" -> handleDetect(sender)
            else -> sendHelp(sender)
        }
        
        return true
    }
    
    private fun handleReload(sender: CommandSender) {
        if (!sender.hasPermission("jade2rebar.admin")) {
            sender.sendMessage(MessageManager.getMessage("command.reload.no-permission"))
            return
        }
        
        Jade2Rebar.instance.reloadConfig()
        MessageManager.reload(Jade2Rebar.instance)
        sender.sendMessage(MessageManager.getMessage("command.reload.success"))
    }
    
    private fun handleStatus(sender: CommandSender) {
        val version = Jade2Rebar.instance.description.version
        val jadePlayerCount = Jade2Rebar.jadePlayers.size
        
        sender.sendMessage(MessageManager.getMessage("command.status.header"))
        sender.sendMessage(MessageManager.getMessage("command.status.version", "version" to version))
        sender.sendMessage(MessageManager.getMessage("command.status.jade-players", "count" to jadePlayerCount))
        
        if (sender is Player && sender.hasPermission("jade2rebar.admin")) {
            sender.sendMessage(MessageManager.getMessage("command.status.active-connections", "count" to jadePlayerCount))
        }
        
        if (Jade2Rebar.jadePlayers.isNotEmpty()) {
            sender.sendMessage(MessageManager.getMessage("command.status.player-list"))
            Jade2Rebar.jadePlayers.forEach { player ->
                sender.sendMessage(MessageManager.getMessage("command.status.player-entry", "name" to player.name))
            }
        }
        
        sender.sendMessage(MessageManager.getMessage("command.status.footer"))
    }
    
    private fun handleDetect(sender: CommandSender) {
        if (sender !is Player) {
            sender.sendMessage(MessageManager.getMessage("command.detect.player-only"))
            return
        }
        
        if (!sender.hasPermission("jade2rebar.admin")) {
            sender.sendMessage(MessageManager.getMessage("command.detect.no-permission"))
            return
        }
        
        sender.sendMessage(MessageManager.getMessage("command.detect.starting"))
        Jade2Rebar.instance.packetSender.sendServerHandshake(sender)
    }
    
    private fun sendHelp(sender: CommandSender) {
        sender.sendMessage(MessageManager.getMessage("command.help.header"))
        sender.sendMessage(MessageManager.getMessage("command.help.reload"))
        sender.sendMessage(MessageManager.getMessage("command.help.status"))
        sender.sendMessage(MessageManager.getMessage("command.help.detect"))
        sender.sendMessage(MessageManager.getMessage("command.help.footer"))
    }
}
