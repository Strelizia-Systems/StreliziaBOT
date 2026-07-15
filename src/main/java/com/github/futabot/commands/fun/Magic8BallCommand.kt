package com.github.futabot.commands.`fun`

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.RandomUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class Magic8BallCommand : Command() {
    override val name = "magicball"
    override val description = "Ask the magic ball for a yes/no answer"
    override val category = CommandCategory.FUN
    override val aliases = listOf("magic", "bola")
    override val usage = "<question>"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.STRING, "question", "Your question", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val question = args.trim().ifEmpty { "Should I stay or should I go?" }
        val answer = RandomUtils.randomFrom(RandomUtils.eightBallAnswers)
        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDF1F Magic Ball",
                description = "**Q:** $question\n**A:** $answer",
                color = EmbedUtils.ANIME_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val question = event.getOption("question")?.asString ?: "..."
        val answer = RandomUtils.randomFrom(RandomUtils.eightBallAnswers)
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDF1F Magic Ball",
                description = "**Q:** $question\n**A:** $answer"
            ).build()
        ).queue()
    }
}
