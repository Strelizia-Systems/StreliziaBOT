package com.github.futabot.commands.owner

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class ShutdownCommand : Command() {
    override val name = "shutdown"
    override val description = "Shut down the bot"
    override val category = CommandCategory.OWNER
    override val aliases = listOf("desligar", "off", "die")
    override val usage = ""
    override val ownerOnly = true
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        event.channel.sendMessageEmbeds(
            EmbedUtils.ownerEmbed(
                "Shutting Down",
                LocaleManager.t("owner.shutdown.success", "en")
            ).build()
        ).queue {
            kotlin.system.exitProcess(0)
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        event.replyEmbeds(
            EmbedUtils.ownerEmbed("Shutting Down", "Goodbye!").build()
        ).queue {
            kotlin.system.exitProcess(0)
        }
    }
}
