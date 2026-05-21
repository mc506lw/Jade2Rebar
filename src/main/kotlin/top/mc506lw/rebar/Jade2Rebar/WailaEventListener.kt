package top.mc506lw.rebar.jade2rebar

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import io.github.pylonmc.rebar.event.RebarBlockWailaEvent

class WailaEventListener(
    private val plugin: Jade2Rebar,
    private val packetSender: PacketEventSender
) : Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    fun onBlockWaila(event: RebarBlockWailaEvent) {
        val player = event.player
        val block = event.block
        val display = event.display ?: return

        if (!Jade2Rebar.hasJadeClient(player)) {
            return
        }

        try {
            val jadeData = WailaDataConverter.convertBlockWailaToJade(block, display, player)
            packetSender.sendBlockDataToJade(player, jadeData)
            event.isCancelled = true
        } catch (e: Exception) {
            plugin.logger.warning("[Jade2Rebar] Failed to forward WAILA data for ${player.name}: ${e.message}")
        }
    }
}
