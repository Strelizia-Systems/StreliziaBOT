package com.github.futabot.commands.`fun`

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class ShipCommand : Command() {
    override val name = "ship"
    override val description = "Calculate the love compatibility between two users"
    override val category = CommandCategory.FUN
    override val aliases = listOf("amor", "love", "lovecalc")
    override val usage = "<@user1> [@user2]"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.USER, "user1", "First user", true),
        OptionData(OptionType.USER, "user2", "Second user")
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(if (event.isFromGuild) event.guild.id else "en")
        val mentions = event.message.mentions.members

        val user1 = event.member
        val user2 = if (mentions.isNotEmpty()) mentions.first() else {
            val members = event.guild.members.filter { it.id != event.author.id && !it.user.isBot }
            if (members.isNotEmpty()) members.random() else {
                event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Not enough users to ship!")).queue()
                return
            }
        }

        val percent = calculateShipPercentage(user1!!.id, user2.id)
        val description = when {
            percent >= 90 -> LocaleManager.t("fun.ship.soulmate", lang)
            percent >= 70 -> LocaleManager.t("fun.ship.good", lang)
            percent >= 40 -> LocaleManager.t("fun.ship.okay", lang)
            percent >= 20 -> LocaleManager.t("fun.ship.bad", lang)
            else -> LocaleManager.t("fun.ship.hate", lang)
        }

        val shipBar = buildShipBar(percent)

        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDC95 ${LocaleManager.t("fun.ship.title", lang)}",
                description = LocaleManager.t("fun.ship.description", lang,
                    "user1" to user1.user.asName,
                    "user2" to user2.user.asName,
                    "percent" to "$percent"
                ),
                color = when {
                    percent >= 70 -> EmbedUtils.SUCCESS_COLOR
                    percent >= 40 -> EmbedUtils.WARNING_COLOR
                    else -> EmbedUtils.ERROR_COLOR
                }
            )
                .addField("\u200B", shipBar, false)
                .addField("\u200B", description, false)
                .setThumbnail(user2.user.effectiveAvatarUrl)
                .build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val user1 = event.member
        val user2 = event.getOption("user2")?.asMember ?: event.guild!!.members
            .filter { it.id != event.user.id && !it.user.isBot }.random()

        val percent = calculateShipPercentage(user1!!.id, user2.id)

        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDC95 Love Calculator",
                description = "**${user1.user.asName}** x **${user2.user.asName}** = **$percent%** love!",
                color = when {
                    percent >= 70 -> EmbedUtils.SUCCESS_COLOR
                    percent >= 40 -> EmbedUtils.WARNING_COLOR
                    else -> EmbedUtils.ERROR_COLOR
                }
            ).build()
        ).queue()
    }

    private fun calculateShipPercentage(id1: String, id2: String): Int {
        val combined = (id1.toLongOrNull() ?: 0L) + (id2.toLongOrNull() ?: 0L)
        return (combined % 101).toInt().coerceIn(0, 100)
    }

    private fun buildShipBar(percent: Int): String {
        val filled = (percent / 10).coerceIn(0, 10)
        val empty = 10 - filled
        return "`" + "\u2764\uFE0F".repeat(filled) + "\u2763".repeat(empty) + "` $percent%"
    }
}
