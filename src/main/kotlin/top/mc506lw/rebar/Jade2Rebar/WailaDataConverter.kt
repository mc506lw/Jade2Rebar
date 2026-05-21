package top.mc506lw.rebar.jade2rebar

import io.github.pylonmc.rebar.block.BlockStorage
import io.github.pylonmc.rebar.waila.WailaDisplay
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextColor
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.block.Block
import org.bukkit.entity.Entity

/**
 * 将Rebar的WAILA数据转换为Jade可识别的格式
 * 
 * 转换流程：
 * Rebar WailaDisplay → NBT CompoundTag → PacketEvents ByteBuf
 */
object WailaDataConverter {
    
    /**
     * 将Rebar的WailaDisplay转换为Jade格式的NBT数据
     */
    fun convertBlockWailaToJade(
        block: Block,
        display: WailaDisplay,
        player: org.bukkit.entity.Player
    ): JadeBlockData {
        val plainText = PlainTextComponentSerializer.plainText().serialize(display.text)
        val rebarBlock = BlockStorage.get(block)
        val namespace = rebarBlock?.key?.namespace ?: "minecraft"
        
        return JadeBlockData(
            position = block.location.toVector(),
            text = display.text,
            plainText = plainText,
            color = convertBossBarColorToJade(display.color),
            overlay = convertOverlayToJade(display.overlay),
            progress = display.progress,
            blockType = block.type,
            blockState = block.blockData.asString,
            namespace = namespace
        )
    }
    
    /**
     * 将实体WailaDisplay转换为Jade格式
     */
    fun convertEntityWailaToJade(
        entity: Entity,
        display: WailaDisplay,
        player: org.bukkit.entity.Player
    ): JadeEntityData {
        val plainText = PlainTextComponentSerializer.plainText().serialize(display.text)
        
        return JadeEntityData(
            entityId = entity.uniqueId,
            entityType = entity.type,
            text = display.text,
            plainText = plainText,
            color = convertBossBarColorToJade(display.color),
            overlay = convertOverlayToJade(display.overlay),
            progress = display.progress
        )
    }
    
    /**
     * 将转换后的数据序列化为字节数组（用于PacketEvents发送）
     */
    fun serializeToBytes(data: JadeBlockData): ByteArray {
        val buffer = java.nio.ByteBuffer.allocate(512).order(java.nio.ByteOrder.BIG_ENDIAN)
        
        // 写入位置信息
        buffer.putDouble(data.position.x)
        buffer.putDouble(data.position.y)
        buffer.putDouble(data.position.z)
        
        // 写入文本（UTF-8编码，先写长度）
        val textBytes = data.plainText.toByteArray(Charsets.UTF_8)
        buffer.putShort(textBytes.size.toShort())
        buffer.put(textBytes)
        
        // 写入颜色ID
        buffer.putInt(data.color.ordinal)
        
        // 写入覆盖层类型
        buffer.putInt(data.overlay.ordinal)
        
        // 写入进度（0.0 - 1.0）
        buffer.putFloat(data.progress)
        
        // 写入方块类型和状态
        val blockTypeBytes = data.blockType.name.toByteArray(Charsets.UTF_8)
        buffer.putShort(blockTypeBytes.size.toShort())
        buffer.put(blockTypeBytes)
        
        val stateBytes = data.blockState.toByteArray(Charsets.UTF_8)
        buffer.putShort(stateBytes.size.toShort())
        buffer.put(stateBytes)
        
        return buffer.array()
    }
    
    fun serializeEntityToBytes(data: JadeEntityData): ByteArray {
        val buffer = java.nio.ByteBuffer.allocate(256).order(java.nio.ByteOrder.BIG_ENDIAN)
        
        // 写入实体UUID
        val uuidBytes = data.entityId.toString().toByteArray(Charsets.UTF_8)
        buffer.putShort(uuidBytes.size.toShort())
        buffer.put(uuidBytes)
        
        // 写入实体类型
        val typeBytes = data.entityType.name.toByteArray(Charsets.UTF_8)
        buffer.putShort(typeBytes.size.toShort())
        buffer.put(typeBytes)
        
        // 写入文本
        val textBytes = data.plainText.toByteArray(Charsets.UTF_8)
        buffer.putShort(textBytes.size.toShort())
        buffer.put(textBytes)
        
        // 写入颜色、覆盖层、进度
        buffer.putInt(data.color.ordinal)
        buffer.putInt(data.overlay.ordinal)
        buffer.putFloat(data.progress)
        
        return buffer.array()
    }
    
    private fun convertBossBarColorToJade(color: net.kyori.adventure.bossbar.BossBar.Color): JadeColor {
        return when (color) {
            net.kyori.adventure.bossbar.BossBar.Color.PINK -> JadeColor.PINK
            net.kyori.adventure.bossbar.BossBar.Color.BLUE -> JadeColor.BLUE
            net.kyori.adventure.bossbar.BossBar.Color.RED -> JadeColor.RED
            net.kyori.adventure.bossbar.BossBar.Color.GREEN -> JadeColor.GREEN
            net.kyori.adventure.bossbar.BossBar.Color.YELLOW -> JadeColor.YELLOW
            net.kyori.adventure.bossbar.BossBar.Color.PURPLE -> JadeColor.PURPLE
            net.kyori.adventure.bossbar.BossBar.Color.WHITE -> JadeColor.WHITE
        }
    }
    
    private fun convertOverlayToJade(overlay: net.kyori.adventure.bossbar.BossBar.Overlay): JadeOverlay {
        return when (overlay) {
            net.kyori.adventure.bossbar.BossBar.Overlay.PROGRESS -> JadeOverlay.PROGRESS
            net.kyori.adventure.bossbar.BossBar.Overlay.NOTCHED_6 -> JadeOverlay.NOTCHED_6
            net.kyori.adventure.bossbar.BossBar.Overlay.NOTCHED_10 -> JadeOverlay.NOTCHED_10
            net.kyori.adventure.bossbar.BossBar.Overlay.NOTCHED_12 -> JadeOverlay.NOTCHED_12
            net.kyori.adventure.bossbar.BossBar.Overlay.NOTCHED_20 -> JadeOverlay.NOTCHED_20
        }
    }
}

/**
 * Jade方块数据结构
 */
data class JadeBlockData(
    val position: org.bukkit.util.Vector,
    val text: Component,
    val plainText: String,
    val color: JadeColor,
    val overlay: JadeOverlay,
    val progress: Float,
    val blockType: org.bukkit.Material,
    val blockState: String,
    val namespace: String
)

/**
 * Jade实体数据结构
 */
data class JadeEntityData(
    val entityId: java.util.UUID,
    val entityType: org.bukkit.entity.EntityType,
    val text: Component,
    val plainText: String,
    val color: JadeColor,
    val overlay: JadeOverlay,
    val progress: Float
)

/**
 * Jade颜色枚举（对应Minecraft原版）
 */
enum class JadeColor {
    PINK, BLUE, RED, GREEN, YELLOW, PURPLE, WHITE
}

/**
 * Jade覆盖层类型
 */
enum class JadeOverlay {
    PROGRESS, NOTCHED_6, NOTCHED_10, NOTCHED_12, NOTCHED_20
}
