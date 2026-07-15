package com.github.futabot.commands.moderation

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
import java.util.concurrent.TimeUnit

class MuteCommand : Command() {
    override val name = "mute"
    override val description = "Mute a user in the server"
    override val category = CommandCategory.MODERATION
    override val aliases = listOf("mutar", "silenciar")
    override val usage = "<@user> <duration> [reason]"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("MODERATE_MEMBERS")
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user to mute", true),
        OptionData(OptionType.STRING, "duration", "Duration (e.g. 10m, 1h, 1d)", true),
        OptionData(OptionType.STRING, "reason", "Reason for the mute")
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(event.guild.id)
        val parts = args.split("\\s+".toRegex())

        if (parts.size < 2) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.invalid_args", lang, "usage" to getFullUsage(event.guild.selfMember.user.name.lowercase() + "!")))
            ).queue()
            return
        }

        val mentions = event.message.mentions.members
        if (mentions.isEmpty()) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("general.invalid_args", lang, "usage" to getFullUsage(event.guild.selfMember.user.name.lowercase() + "!")))).queue()
            return
        }

        val target = mentions.first()
        if (target.id == event.author.id) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("mod.mute.self", lang))).queue()
            return
        }

        if (!target.isTimedOut) {
            val durationStr = args.replace(Regex("<@!?\\d+>"), "").trim().split("\\s+".toRegex()).firstOrNull() ?: ""
            val durationMs = TimeUtils.parseDuration(durationStr)

            if (durationMs == null) {
                event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("giveaway.invalid_duration", lang))).queue()
                return
            }

            val reason = args.replace(Regex("<@!?\\d+>"), "").trim().removePrefix(durationStr).trim()
                .ifEmpty { "No reason provided" }

            target.timeoutFor(durationMs, TimeUnit.MILLISECONDS).reason(reason).queue {
                event.channel.sendMessageEmbeds(
                    EmbedUtils.moderationEmbed(
                        LocaleManager.t("mod.mute.title", lang),
                        LocaleManager.t("mod.mute.success", lang, "user" to target.user.asName, "duration" to TimeUtils.formatDuration(durationMs))
                    )
                        .addField("Reason", reason, false)
                        .addField("Moderator", event.author.asName, false)
                        .setThumbnail(target.user.effectiveAvatarUrl)
                        .build()
                ).queue()
            }
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val lang = DatabaseManager.getGuildLanguage(event.guild?.id ?: "en")
        val target = event.getOption("user")?.asMember ?: return
        val durationStr = event.getOption("duration")?.asString ?: return
        val reason = event.getOption("reason")?.asString ?: "No reason provided"

        if (target.id == event.user.id) {
            event.replyEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("mod.mute.self", lang))).setEphemeral(true).queue()
            return
        }

        val durationMs = TimeUtils.parseDuration(durationStr) ?: run {
            event.replyEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("giveaway.invalid_duration", lang))).setEphemeral(true).queue()
            return
        }

        target.timeoutFor(durationMs, TimeUnit.MILLISECONDS).reason(reason).queue {
            event.replyEmbeds(
                EmbedUtils.moderationEmbed(
                    LocaleManager.t("mod.mute.title", lang),
                    LocaleManager.t("mod.mute.success", lang, "user" to target.user.asName, "duration" to TimeUtils.formatDuration(durationMs))
                )
                    .addField("Reason", reason, false)
                    .addField("Moderator", event.user.asName, false)
                    .build()
            ).queue()
        }
    }
}
