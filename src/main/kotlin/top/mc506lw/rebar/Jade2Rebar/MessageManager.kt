package top.mc506lw.rebar.jade2rebar

import org.bukkit.ChatColor
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File

object MessageManager {
    private var messages: FileConfiguration? = null
    private var currentLocale = "zh_CN"

    fun init(plugin: Jade2Rebar) {
        currentLocale = plugin.config.getString("language.locale", "zh_CN") ?: "zh_CN"
        loadMessages(plugin)
    }

    private fun loadMessages(plugin: Jade2Rebar) {
        val fileName = "messages_$currentLocale.yml"
        val file = File(plugin.dataFolder, fileName)
        
        if (file.exists()) {
            messages = YamlConfiguration.loadConfiguration(file)
        } else {
            plugin.logger.warning("[Jade2Rebar] Language file not found: $fileName, falling back to en_US")
            val fallbackFile = File(plugin.dataFolder, "messages_en_US.yml")
            if (fallbackFile.exists()) {
                messages = YamlConfiguration.loadConfiguration(fallbackFile)
            }
        }
    }

    fun getMessage(key: String, vararg params: Pair<String, Any>): String {
        var message = messages?.getString(key) ?: key
        
        params.forEach { (paramKey, paramValue) ->
            message = message.replace("{$paramKey}", paramValue.toString())
        }
        
        return translateColorCodes(message)
    }

    private fun translateColorCodes(message: String): String {
        var result = message
        
        result = result.replace("#{", "&hash{")
        
        val hexPattern = Regex("&hash\\{([A-Fa-f0-9]{6})\\}")
        result = hexPattern.replace(result) { matchResult ->
            val hexCode = matchResult.groupValues[1]
            "\u00A7x\u00A7${hexCode[0]}\u00A7${hexCode[1]}\u00A7${hexCode[2]}\u00A7${hexCode[3]}\u00A7${hexCode[4]}\u00A7${hexCode[5]}"
        }
        
        result = ChatColor.translateAlternateColorCodes('&', result)
        
        return result
    }

    fun reload(plugin: Jade2Rebar) {
        currentLocale = plugin.config.getString("language.locale", "zh_CN") ?: "zh_CN"
        loadMessages(plugin)
    }

    fun getCurrentLocale(): String = currentLocale
}
