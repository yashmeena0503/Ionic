package foo.starred.ionic.module.impl.general.macro

import com.google.gson.JsonElement
import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder

sealed interface Action {
    val type: String

    companion object {
        val CODEC: Codec<Action> = Codec.STRING.dispatch("type", Action::type) { type ->
            when (type) {
                "chat" -> Chat.CODEC
                else -> error("Unknown action type: $type")
            }
        }
    }
}

data class Chat(val text: String) : Action {
    override val type = "chat"

    companion object {
        val CODEC: MapCodec<Chat> = RecordCodecBuilder.mapCodec { i ->
            i.group(Codec.STRING.fieldOf("text").forGetter(Chat::text)).apply(i, ::Chat)
        }
    }
}

data class Node(
    val id: String,
    val type: String,
    val params: Map<String, JsonElement>,
    val x: Float, val y: Float,
)

data class Macro(
    val name: String,
    val nodes: List<Node>,
)
