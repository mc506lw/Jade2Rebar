package top.mc506lw.rebar.jade2rebar

import org.bukkit.entity.Player
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream

class PacketEventSender(private val plugin: Jade2Rebar) {

    companion object {
        const val CHANNEL_CLIENT_HANDSHAKE = "jade:client_handshake"
        const val CHANNEL_SERVER_HANDSHAKE = "jade:server_handshake"
        const val CHANNEL_RECEIVE_DATA = "jade:receive_data"
        const val CHANNEL_REQUEST_BLOCK = "jade:request_block"
        const val CHANNEL_REQUEST_ENTITY = "jade:request_entity"

        const val JADE_PROTOCOL_VERSION = "9"

        private const val TAG_END = 0.toByte()
        private const val TAG_COMPOUND = 10.toByte()
        private const val TAG_INT = 3.toByte()
        private const val TAG_STRING = 8.toByte()
        private const val TAG_BYTE_ARRAY = 7.toByte()
        private const val TAG_LIST = 9.toByte()
    }

    private val wailaCache = mutableMapOf<java.util.UUID, CachedWailaData>()

    data class CachedWailaData(
        val x: Int, val y: Int, val z: Int,
        val blockId: String,
        val plainText: String,
        val progress: Float,
        val namespace: String
    )

    fun sendServerHandshake(player: Player) {
        try {
            val buffer = ByteArrayOutputStream()
            val output = DataOutputStream(buffer)
            try {
                writeVarInt(output, 0)
                writeVarInt(output, 0)
                writeVarInt(output, 0)
                writeVarInt(output, 0)
            } finally {
                output.close()
            }
            val data = buffer.toByteArray()
            player.sendPluginMessage(plugin, CHANNEL_SERVER_HANDSHAKE, data)
        } catch (e: Exception) {
            plugin.logger.warning("[Jade2Rebar] Failed to send handshake to ${player.name}: ${e.message}")
        }
    }

    fun sendBlockDataToJade(player: Player, data: JadeBlockData) {
        if (!player.isOnline) return
        try {
            val cached = CachedWailaData(
                x = data.position.blockX,
                y = data.position.blockY,
                z = data.position.blockZ,
                blockId = "minecraft:" + data.blockType.name.lowercase(),
                plainText = data.plainText,
                progress = data.progress,
                namespace = data.namespace
            )
            wailaCache[player.uniqueId] = cached

            val nbtData = createBlockResponseNbt(cached)
            player.sendPluginMessage(plugin, CHANNEL_RECEIVE_DATA, nbtData)
        } catch (e: Exception) {
            plugin.logger.warning("[Jade2Rebar] Failed to send block data for ${player.name}: ${e.message}")
        }
    }

    fun handleBlockRequest(player: Player, requestData: ByteArray) {
        try {
            val cached = wailaCache[player.uniqueId]
            if (cached != null) {
                val nbtData = createBlockResponseNbt(cached)
                player.sendPluginMessage(plugin, CHANNEL_RECEIVE_DATA, nbtData)
            } else {
                val emptyNbt = byteArrayOf(TAG_COMPOUND, TAG_END)
                player.sendPluginMessage(plugin, CHANNEL_RECEIVE_DATA, emptyNbt)
            }
        } catch (e: Exception) {
            plugin.logger.warning("[Jade2Rebar] Failed to handle block request from ${player.name}: ${e.message}")
        }
    }

    private fun createBlockResponseNbt(cached: CachedWailaData): ByteArray {
        val buffer = ByteArrayOutputStream()
        val output = DataOutputStream(buffer)
        try {
            output.writeByte(TAG_COMPOUND.toInt())

            writeNbtInt(output, "x", cached.x)
            writeNbtInt(output, "y", cached.y)
            writeNbtInt(output, "z", cached.z)
            writeNbtString(output, "BlockId", cached.blockId)

            if (cached.plainText.isNotEmpty()) {
                val nameBytes = encodeLiteralComponent(cached.plainText)
                writeNbtByteArray(output, "jade:object_name", nameBytes)
            }

            output.writeByte(TAG_END.toInt())
        } finally {
            output.close()
        }
        return buffer.toByteArray()
    }

    private fun encodeLiteralComponent(text: String): ByteArray {
        val buffer = ByteArrayOutputStream()
        val output = DataOutputStream(buffer)
        try {
            output.writeByte(TAG_COMPOUND.toInt())
            output.writeByte(TAG_STRING.toInt())
            writeNbtName(output, "text")
            writeNbtName(output, text)
            output.writeByte(TAG_END.toInt())
        } finally {
            output.close()
        }
        return buffer.toByteArray()
    }

    private fun writeNbtInt(output: DataOutputStream, name: String, value: Int) {
        output.writeByte(TAG_INT.toInt())
        writeNbtName(output, name)
        output.writeInt(value)
    }

    private fun writeNbtString(output: DataOutputStream, name: String, value: String) {
        output.writeByte(TAG_STRING.toInt())
        writeNbtName(output, name)
        writeNbtName(output, value)
    }

    private fun writeNbtByteArray(output: DataOutputStream, name: String, data: ByteArray) {
        output.writeByte(TAG_BYTE_ARRAY.toInt())
        writeNbtName(output, name)
        output.writeInt(data.size)
        output.write(data)
    }

    private fun writeNbtName(output: DataOutputStream, value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        output.writeShort(bytes.size)
        output.write(bytes)
    }

    private fun writeVarInt(output: DataOutputStream, value: Int) {
        var remaining = value
        while ((remaining and -128) != 0) {
            output.writeByte((remaining and 127) or 128)
            remaining = remaining ushr 7
        }
        output.writeByte(remaining and 127)
    }

    fun cleanupPlayer(player: Player) {
        wailaCache.remove(player.uniqueId)
    }
}
