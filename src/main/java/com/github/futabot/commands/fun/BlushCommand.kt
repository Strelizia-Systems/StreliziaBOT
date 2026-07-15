package com.github.futabot.commands.`fun`

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class BlushCommand : Command() {
    override val name = "blush"
    override val description = "Blush!"
    override val category = CommandCategory.FUN
    override val aliases = listOf("corado")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDE33 Blush",
                description = "**${event.author.asName}** is blushing! \uD83D\uDE33",
                color = EmbedUtils.FUTABA_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDE33 Blush",
                description = "**${event.user.asName}** is blushing! \uD83D\uDE33"
            ).build()
        ).queue()
    }
}
