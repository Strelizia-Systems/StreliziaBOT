package com.github.futabot.commands.`fun`

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class CryCommand : Command() {
    override val name = "cry"
    override val description = "Cry..."
    override val category = CommandCategory.FUN
    override val aliases = listOf("chorar")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDE22 Cry",
                description = "**${event.author.asName}** is crying... \uD83D\uDE22",
                color = EmbedUtils.INFO_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDE22 Cry",
                description = "**${event.user.asName}** is crying... \uD83D\uDE22"
            ).build()
        ).queue()
    }
}
