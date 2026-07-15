package com.github.futabot.commands.giveaway

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.TimeUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class GiveawayCommand : Command() {
    override val name = "giveaway"
    override val description = "Create a giveaway"
    override val category = CommandCategory.GIVEAWAY
    override val aliases = listOf("sorteio", "give")
    override val usage = "<duration> <winners> <prize>"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("MANAGE_SERVER")
    override val options = listOf(
        OptionData(OptionType.STRING, "duration", "Duration (e.g. 1h, 30m, 1d)", true),
        OptionData(OptionType.INTEGER, "winners", "Number of winners", true),
        OptionData(OptionType.STRING, "prize", "The prize to give away", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(event.guild.id)
        val parts = args.split("\\s+".toRegex(), limit = 3)

        if (parts.size < 3) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.invalid_args", lang, "usage" to getFullUsage(event.guild.selfMember.user.name.lowercase() + "!")))
            ).queue()
            return
        }

        val durationMs = TimeUtils.parseDuration(parts[0])
        if (durationMs == null) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("giveaway.invalid_duration", lang))).queue()
            return
        }

        val winnerCount = parts[1].toIntOrNull() ?: run {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("giveaway.invalid_amount", lang))).queue()
            return
        }

        if (winnerCount < 1) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("giveaway.invalid_amount", lang))).queue()
            return
        }

        val prize = parts[2]
        val endTime = System.currentTimeMillis() + durationMs

        val giveawayEmbed = EmbedUtils.giveawayEmbed(
            prize = prize,
            host = event.author.asName,
            endTime = TimeUtils.formatRelativeTime(endTime),
            emoji = "\uD83C\uDF89"
        )

        event.channel.sendMessageEmbeds(giveawayEmbed).queue { msg ->
            msg.addReaction("\uD83C\uDF89").queue()

            DatabaseManager.createGiveaway(
                msg.id,
                event.channel.id,
                event.guild.id,
                event.author.id,
                prize,
                winnerCount,
                endTime
            )

            event.channel.sendMessageEmbeds(
                EmbedUtils.successEmbed(
                    LocaleManager.t("giveaway.created", lang, "channel" to event.channel.asMention)
                )
            ).queue()
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val durationStr = event.getOption("duration")?.asString ?: return
        val winnerCount = event.getOption("winners")?.asLong?.toInt() ?: return
        val prize = event.getOption("prize")?.asString ?: return

        if (winnerCount < 1) {
            event.replyEmbeds(EmbedUtils.errorEmbed("Winner count must be at least 1!")).setEphemeral(true).queue()
            return
        }

        val durationMs = TimeUtils.parseDuration(durationStr) ?: run {
            event.replyEmbeds(EmbedUtils.errorEmbed("Invalid duration!")).setEphemeral(true).queue()
            return
        }

        val endTime = System.currentTimeMillis() + durationMs

        event.replyEmbeds(
            EmbedUtils.successEmbed("Giveaway started! Check ${event.channel.asMention}")
        ).queue()

        val giveawayEmbed = EmbedUtils.giveawayEmbed(
            prize = prize,
            host = event.user.asName,
            endTime = TimeUtils.formatRelativeTime(endTime),
            emoji = "\uD83C\uDF89"
        )

        event.channel.sendMessageEmbeds(giveawayEmbed).queue { msg ->
            msg.addReaction("\uD83C\uDF89").queue()
            DatabaseManager.createGiveaway(msg.id, event.channel.id, event.guild!!.id, event.user.id, prize, winnerCount, endTime)
        }
    }
}
