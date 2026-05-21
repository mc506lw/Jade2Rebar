package top.mc506lw.rebar.jade2rebar

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.plugin.messaging.PluginMessageListener

class Jade2Rebar : JavaPlugin(), Listener, PluginMessageListener {

    companion object {
        lateinit var instance: Jade2Rebar
            private set

        val jadePlayers = mutableSetOf<org.bukkit.entity.Player>()

        fun hasJadeClient(player: org.bukkit.entity.Player): Boolean {
            return player in jadePlayers
        }
    }

    private lateinit var wailaListener: WailaEventListener
    lateinit var packetSender: PacketEventSender
        private set

    override fun onLoad() {
        instance = this
    }

    override fun onEnable() {
        ResourceManager.initResources(this)
        reloadConfig()

        MessageManager.init(this)

        registerMessagingChannels()

        packetSender = PacketEventSender(this)
        wailaListener = WailaEventListener(this, packetSender)

        server.pluginManager.registerEvents(wailaListener, this)
        server.pluginManager.registerEvents(this, this)

        getCommand("jade2rebar")?.setExecutor(Jade2RebarCommand())
        getCommand("jade2rebar")?.tabCompleter = Jade2RebarTabCompleter()
    }

    private fun registerMessagingChannels() {
        val messenger = server.messenger

        listOf(
            PacketEventSender.CHANNEL_SERVER_HANDSHAKE,
            PacketEventSender.CHANNEL_RECEIVE_DATA
        ).forEach { channel ->
            messenger.registerOutgoingPluginChannel(this, channel)
        }

        listOf(
            PacketEventSender.CHANNEL_CLIENT_HANDSHAKE,
            PacketEventSender.CHANNEL_REQUEST_BLOCK,
            PacketEventSender.CHANNEL_REQUEST_ENTITY
        ).forEach { channel ->
            messenger.registerIncomingPluginChannel(this, channel, this)
        }
    }

    @EventHandler
    fun onPlayerJoin(event: PlayerJoinEvent) {
        server.scheduler.runTaskLater(this, Runnable {
            packetSender.sendServerHandshake(event.player)
            jadePlayers.add(event.player)
        }, 40L)
    }

    @EventHandler
    fun onPlayerQuit(event: PlayerQuitEvent) {
        jadePlayers.remove(event.player)
        packetSender.cleanupPlayer(event.player)
    }

    override fun onPluginMessageReceived(channel: String, player: Player, message: ByteArray) {
        when (channel) {
            PacketEventSender.CHANNEL_CLIENT_HANDSHAKE -> {
                handleClientHandshake(player, message)
            }
            PacketEventSender.CHANNEL_REQUEST_BLOCK -> {
                packetSender.handleBlockRequest(player, message)
            }
            PacketEventSender.CHANNEL_REQUEST_ENTITY -> {
            }
        }
    }

    private fun handleClientHandshake(player: Player, data: ByteArray) {
        try {
            val clientVersion = if (data.isNotEmpty()) {
                parseMinecraftString(data) ?: "unknown"
            } else {
                "unknown"
            }

            if (player !in jadePlayers) {
                jadePlayers.add(player)
            }

            packetSender.sendServerHandshake(player)
        } catch (e: Exception) {
            logger.warning("[Jade2Rebar] Failed to process client handshake for ${player.name}: ${e.message}")
        }
    }

    private fun parseMinecraftString(data: ByteArray): String? {
        return try {
            var offset = 0
            var length = 0
            var shift = 0
            while (offset < data.size) {
                val b = data[offset++].toInt() and 0xFF
                length = length or ((b and 0x7F) shl shift)
                if (b and 0x80 == 0) break
                shift += 7
            }
            if (offset + length <= data.size) {
                String(data, offset, length, Charsets.UTF_8)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    override fun onDisable() {
        jadePlayers.clear()
    }
}
