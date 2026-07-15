package com.github.futabot.commands.anime

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.RandomUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class AnimeQuoteCommand : Command() {
    override val name = "animequote"
    override val description = "Get a random anime quote"
    override val category = CommandCategory.ANIME
    override val aliases = listOf("animefrase", "aniquote")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val quote = RandomUtils.randomFrom(RandomUtils.animeQuotes) ?: return
        val parts = quote.split(" - ", limit = 2)
        val text = parts.getOrElse(0) { quote }
        val author = parts.getOrElse(1) { "Unknown" }

        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDF0C Anime Quote",
                color = EmbedUtils.ANIME_COLOR
            )
                .setDescription("*\"$text\"*")
                .setFooter("— $author")
                .build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val quote = RandomUtils.randomFrom(RandomUtils.animeQuotes) ?: return
        val parts = quote.split(" - ", limit = 2)
        val text = parts.getOrElse(0) { quote }
        val author = parts.getOrElse(1) { "Unknown" }

        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDF0C Anime Quote",
                color = EmbedUtils.ANIME_COLOR
            )
                .setDescription("*\"$text\"*")
                .setFooter("\u2014 $author")
                .build()
        ).queue()
    }
}
