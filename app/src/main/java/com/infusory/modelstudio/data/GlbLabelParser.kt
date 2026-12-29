package com.infusory.modelstudio.data

import android.content.Context
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Reads the JSON chunk of a GLB v2 file and extracts nodes whose extras.prop is a string.
 */
object GlbLabelParser {
    fun parse(context: Context, assetPath: String): List<ModelLabel> = runCatching {
        context.assets.open(assetPath).use { input ->
            val bytes = input.readBytes()
            require(bytes.size >= 20)
            val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
            require(buffer.int == 0x46546C67) { "Not a GLB file" }
            require(buffer.int == 2) { "Only GLB v2 is supported" }
            buffer.int // total length
            var json: String? = null
            while (buffer.remaining() >= 8) {
                val length = buffer.int
                val type = buffer.int
                if (length < 0 || length > buffer.remaining()) break
                val chunk = ByteArray(length)
                buffer.get(chunk)
                if (type == 0x4E4F534A) {
                    json = chunk.toString(Charsets.UTF_8).trimEnd('\u0000', ' ', '\n', '\r', '\t')
                    break
                }
            }
            val nodes = JSONObject(requireNotNull(json)).optJSONArray("nodes") ?: return@use emptyList()
            buildList {
                for (i in 0 until nodes.length()) {
                    val node = nodes.optJSONObject(i) ?: continue
                    val label = node.optJSONObject("extras")?.optString("prop")
                        ?.takeIf { !it.isNullOrBlank() && it != "null" }
                        ?: continue
                    val name = node.optString("name").takeIf { it.isNotBlank() }
                    val t = node.optJSONArray("translation")
                    add(
                        ModelLabel(
                            text = label,
                            nodeName = name,
                            nodeIndex = i,
                            x = t?.optDouble(0, 0.0)?.toFloat() ?: 0f,
                            y = t?.optDouble(1, 0.0)?.toFloat() ?: 0f,
                            z = t?.optDouble(2, 0.0)?.toFloat() ?: 0f
                        )
                    )
                }
            }
        }
    }.getOrDefault(emptyList())
}

data class ModelLabel(
    val text: String,
    val nodeName: String? = null,
    val nodeIndex: Int = -1,
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
)
