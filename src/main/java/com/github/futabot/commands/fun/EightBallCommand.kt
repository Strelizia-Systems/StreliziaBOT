package com.github.futabot.commands.`fun`

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.RandomUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class EightBallCommand : Command() {
    override val name = "8ball"
    override val description = "Ask the magic 8 ball a question"
    override val category = CommandCategory.FUN
    override val aliases = listOf("eightball", "magic8ball")
    override val usage = "<question>"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.STRING, "question", "Your question to the magic 8 ball", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(if (event.isFromGuild) event.guild.id else "en")
        val question = args.trim().ifEmpty { "..." }
        val answer = RandomUtils.randomFrom(RandomUtils.eightBallAnswers)

        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDFB2 Magic 8 Ball",
                color = EmbedUtils.ANIME_COLOR
            )
                .addField(
                    LocaleManager.t("fun.eightball.question", lang, "question" to question),
                    LocaleManager.t("fun.eightball.answer", lang, "answer" to answer),
                    false
                )
                .build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val question = event.getOption("question")?.asString ?: "..."
        val answer = RandomUtils.randomFrom(RandomUtils.eightBallAnswers)

        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDFB2 Magic 8 Ball",
                color = EmbedUtils.ANIME_COLOR
            )
                .addField("Question: $question", "Answer: $answer", false)
                .build()
        ).queue()
    }
}
