package top.mc506lw.rebar.jade2rebar

import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object ResourceManager {
    
    fun saveResourceIfNotExists(plugin: JavaPlugin, resourcePath: String, replace: Boolean = false) {
        if (resourcePath.isEmpty()) return
        
        val dataFolder = plugin.dataFolder
        val outFile = File(dataFolder, resourcePath)
        
        if (outFile.exists() && !replace) return
        
        val resStream: InputStream? = plugin.getResource(resourcePath)
        if (resStream == null) {
            plugin.logger.warning("[Jade2Rebar] Could not save $resourcePath to $outFile: Resource not found")
            return
        }
        
        outFile.parentFile?.mkdirs()
        
        FileOutputStream(outFile).use { out ->
            resStream.use { input ->
                input.copyTo(out)
            }
        }
    }

    fun initResources(plugin: Jade2Rebar) {
        plugin.saveDefaultConfig()
        
        listOf(
            "messages_zh_CN.yml",
            "messages_en_US.yml"
        ).forEach { fileName ->
            saveResourceIfNotExists(plugin, fileName)
        }
    }
}
