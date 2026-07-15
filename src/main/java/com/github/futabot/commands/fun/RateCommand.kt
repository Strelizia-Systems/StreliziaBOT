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

class RateCommand : Command() {
    override val name = "rate"
    override val description = "Rate a user from 0 to 10"
    override val category = CommandCategory.FUN
    override val aliases = listOf("avaliar", "nota", "score")
    override val usage = "[@user]"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user to rate")
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(if (event.isFromGuild) event.guild.id else "en")
        val mentions = event.message.mentions.members
        val target = if (mentions.isNotEmpty()) mentions.first() else event.member
        val score = RandomUtils.randomFrom(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)

        val stars = buildString {
            for (i in 1..10) {
                if (i <= score) append("\u2B50") else append("\u2606")
            }
        }

        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDD0D ${LocaleManager.t("fun.rate.title", lang)}",
                description = LocaleManager.t("fun.rate.description", lang,
                    "user" to target!!.user.asName,
                    "score" to "$score"
                ),
                color = EmbedUtils.FUTABA_COLOR
            )
                .addField("Rating", stars, false)
                .setThumbnail(target.user.effectiveAvatarUrl)
                .build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val target = event.getOption("user")?.asMember ?: event.member
        val score = RandomUtils.randomFrom(1, 2, 3, 4, 5, 6, 7, 8, 9, 10)

        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDD0D Rating",
                description = "I rate **${target!!.user.asName}** a **$score**/10!"
            ).setThumbnail(target.user.effectiveAvatarUrl).build()
        ).queue()
    }
}
