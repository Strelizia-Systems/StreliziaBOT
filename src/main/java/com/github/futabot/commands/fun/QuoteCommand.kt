package com.github.futabot.commands.`fun`

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.RandomUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class QuoteCommand : Command() {
    override val name = "quote"
    override val description = "Get a random anime quote"
    override val category = CommandCategory.FUN
    override val aliases = listOf("frase", "citação")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val quote = RandomUtils.randomFrom(RandomUtils.animeQuotes) ?: return
        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDF0C Random Anime Quote",
                description = "*$quote*",
                color = EmbedUtils.ANIME_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val quote = RandomUtils.randomFrom(RandomUtils.animeQuotes) ?: return
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDF0C Random Anime Quote",
                description = "*$quote*"
            ).build()
        ).queue()
    }
}
