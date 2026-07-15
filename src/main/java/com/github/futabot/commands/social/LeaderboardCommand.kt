package com.github.futabot.commands.social

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class LeaderboardCommand : Command() {
    override val name = "leaderboard"
    override val description = "View the server's XP leaderboard"
    override val category = CommandCategory.SOCIAL
    override val aliases = listOf("top", "ranking", "lb")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = true

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(event.guild.id)
        val leaderboard = DatabaseManager.getLeaderboard(event.guild.id)

        if (leaderboard.isEmpty()) {
            event.channel.sendMessageEmbeds(EmbedUtils.infoEmbed("Leaderboard", "No data yet!")).queue()
            return
        }

        val medals = listOf("\uD83E\uDD47", "\uD83E\uDD48", "\uD83E\uDD49")

        val embed = EmbedUtils.defaultEmbed(
            title = "\uD83C\uDFC6 ${LocaleManager.t("social.leaderboard.title", lang)} - ${event.guild.name}",
            description = buildString {
                leaderboard.forEachIndexed { index, (userId, xp, level) ->
                    val medal = medals.getOrElse(index) { "#${index + 1}" }
                    append("$medal <@$userId> - Level **$level** ($xp XP)\n")
                }
            },
            color = EmbedUtils.FUTABA_COLOR
        ).setThumbnail(event.guild.iconUrl)

        event.channel.sendMessageEmbeds(embed.build()).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val guild = event.guild ?: return
        val leaderboard = DatabaseManager.getLeaderboard(guild.id)

        if (leaderboard.isEmpty()) {
            event.replyEmbeds(EmbedUtils.infoEmbed("Leaderboard", "No data yet!")).queue()
            return
        }

        val medals = listOf("\uD83E\uDD47", "\uD83E\uDD48", "\uD83E\uDD49")
        val embed = EmbedUtils.defaultEmbed(
            title = "\uD83C\uDFC6 Leaderboard - ${guild.name}",
            color = EmbedUtils.FUTABA_COLOR
        )

        leaderboard.forEachIndexed { index, (userId, xp, level) ->
            val medal = medals.getOrElse(index) { "#${index + 1}" }
            embed.addField("$medal <@$userId>", "Level $level | $xp XP", false)
        }

        event.replyEmbeds(embed.build()).queue()
    }
}
