package foo.starred.ionic.module.impl.general.macro

import com.mojang.blaze3d.platform.InputConstants
import com.mojang.serialization.Codec
import foo.starred.ionic.annotation.impl.LoadableIonicModule
import foo.starred.ionic.api.command.command
import foo.starred.ionic.api.messaging.impl.MessagingAPI.displayAsMod
import foo.starred.ionic.api.storage.JsonStore
import foo.starred.ionic.config.dsl.impl.category.ConfigCategory
import foo.starred.ionic.config.theme.impl.catppuccin.MochaColorScheme
import foo.starred.ionic.event.impl.InputEvent
import foo.starred.ionic.event.impl.PacketEvent
import foo.starred.ionic.module.base.Module
import foo.starred.kontext.abstraction.text.measurer.MinecraftFontMeasurer
import foo.starred.kontext.abstraction.text.renderer.MinecraftFontRenderer
import foo.starred.kontext.api.storage.impl.generic.extension.mutableMap
import net.minecraft.network.protocol.game.ServerboundChatPacket

@LoadableIonicModule
object Macro : Module(
    "Macro",
    "Easy to create macros!",
    ConfigCategory.GENERAL
) {
    private val stopRecordingKey by config.keybind("Stop recording key", InputConstants.KEY_F8)

    private val recordings = JsonStore("features/MacroRecordings")
        .mutableMap("recordings", Codec.STRING, Action.CODEC.listOf())
    private var recording: String? = null // non-null = recording, value = save name
    private val actions = mutableListOf<Action>()

    private val recordingLabel by config.hud("Recording label") {
        preview {
            MinecraftFontRenderer.extract(graphics, "REC foo", color = MochaColorScheme.Red.argb)
        }
        constrain {
            MinecraftFontMeasurer.constrain("REC foo")
        }
        render {
            val name = recording ?: return@render
            MinecraftFontRenderer.extract(graphics, "REC $name", color = MochaColorScheme.Red.argb)
        }
    }

    init {
        fun stopRecording() {
            val name = recording ?: return
            recordings.update { put(name, actions.toList()) }
            recording = null
            "Saved <aqua>$name <gray>(${actions.size} actions)".displayAsMod()
        }

        command {
            "macro" / "record" / string("name") {
                if (!enabled) return@string "Enable Macro!".displayAsMod()
                if (recording != null) return@string "Already recording! Press the stop key to save.".displayAsMod()
                val name = string("name")
                actions.clear()
                recording = name
                "Recording <aqua>$name<gray>. Press the stop key to save.".displayAsMod()
            }

            on<InputEvent.Keyboard.Press> {
                if (recording == null) return@on
                if (keyEvent.key != stopRecordingKey.value) return@on
                stopRecording()
            }

            on<PacketEvent.Send, ServerboundChatPacket> {
                if (recording == null) return@on
                actions += Chat(message())
            }
        }
    }
}
