package top.mc506lw.rebar.jade2rebar

import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * 当检测到玩家安装了Jade客户端时触发此事件
 */
class JadeClientDetectedEvent(
    val player: Player,
    val jadeVersion: String
) : Event() {
    
    companion object {
        @JvmStatic
        private val handlerList = HandlerList()
        
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
    
    override fun getHandlers(): HandlerList = handlerList
}
