package top.mc506lw.rebar.jade2rebar

import org.bukkit.command.Command
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

class Jade2RebarTabCompleter : TabCompleter {
    
    private val subCommands = listOf("reload", "status", "detect")
    private val adminSubCommands = listOf("reload", "detect")
    
    override fun onTabComplete(
        sender: CommandSender,
        command: Command,
        alias: String,
        args: Array<out String>
    ): MutableList<String> {
        val completions = mutableListOf<String>()
        
        when (args.size) {
            1 -> {
                val input = args[0].lowercase()
                if (sender.hasPermission("jade2rebar.admin")) {
                    completions.addAll(subCommands.filter { it.startsWith(input) })
                } else {
                    completions.addAll(
                        subCommands.filter { 
                            !adminSubCommands.contains(it) && it.startsWith(input) 
                        }
                    )
                }
            }
            else -> {
                return mutableListOf()
            }
        }
        
        return completions
    }
}
