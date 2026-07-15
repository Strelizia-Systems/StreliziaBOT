package com.github.futabot.commands.`fun`

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.RandomUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class SmugCommand : Command() {
    override val name = "smug"
    override val description = "Be smug~"
    override val category = CommandCategory.FUN
    override val aliases = listOf("orgulhoso", "arrogante")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDE0F Smug",
                description = "**${event.author.asName}** is being smug~ \uD83D\uDE0F",
                color = EmbedUtils.ANIME_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDE0F Smug",
                description = "**${event.user.asName}** is being smug~ \uD83D\uDE0F"
            ).build()
        ).queue()
    }
}
