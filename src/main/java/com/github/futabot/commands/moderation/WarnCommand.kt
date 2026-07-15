package com.github.futabot.commands.moderation

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class WarnCommand : Command() {
    override val name = "warn"
    override val description = "Warn a user"
    override val category = CommandCategory.MODERATION
    override val aliases = listOf("advertir", "aviso")
    override val usage = "<@user> <reason>"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("MODERATE_MEMBERS")
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user to warn", true),
        OptionData(OptionType.STRING, "reason", "Reason for the warning", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(event.guild.id)
        val mentions = event.message.mentions.members

        if (mentions.isEmpty()) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.invalid_args", lang, "usage" to getFullUsage(event.guild.selfMember.user.name.lowercase() + "!")))
            ).queue()
            return
        }

        val target = mentions.first()
        if (target.id == event.author.id) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("mod.warn.self", lang))).queue()
            return
        }

        val reason = args.replace(Regex("<@!?\\d+>"), "").trim().ifEmpty { "No reason provided" }

        DatabaseManager.addWarning(target.id, event.guild.id, event.author.id, reason)
        val warningCount = DatabaseManager.getWarnings(target.id, event.guild.id)

        event.channel.sendMessageEmbeds(
            EmbedUtils.moderationEmbed(
                LocaleManager.t("mod.warn.title", lang),
                LocaleManager.t("mod.warn.success", lang, "user" to target.user.asName)
            )
                .addField("Reason", reason, false)
                .addField("Total Warnings", "$warningCount", true)
                .addField("Moderator", event.author.asName, true)
                .setThumbnail(target.user.effectiveAvatarUrl)
                .build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val lang = DatabaseManager.getGuildLanguage(event.guild?.id ?: "en")
        val target = event.getOption("user")?.asMember ?: return
        val reason = event.getOption("reason")?.asString ?: "No reason provided"

        if (target.id == event.user.id) {
            event.replyEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("mod.warn.self", lang))).setEphemeral(true).queue()
            return
        }

        DatabaseManager.addWarning(target.id, event.guild!!.id, event.user.id, reason)
        val warningCount = DatabaseManager.getWarnings(target.id, event.guild!!.id)

        event.replyEmbeds(
            EmbedUtils.moderationEmbed(
                LocaleManager.t("mod.warn.title", lang),
                LocaleManager.t("mod.warn.success", lang, "user" to target.user.asName)
            )
                .addField("Reason", reason, false)
                .addField("Total Warnings", "$warningCount", true)
                .addField("Moderator", event.user.asName, true)
                .build()
        ).queue()
    }
}
