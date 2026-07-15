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

class BanCommand : Command() {
    override val name = "ban"
    override val description = "Ban a user from the server"
    override val category = CommandCategory.MODERATION
    override val aliases = listOf("banir")
    override val usage = "<@user> [reason]"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("BAN_MEMBERS")
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user to ban", true),
        OptionData(OptionType.STRING, "reason", "Reason for the ban")
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(event.guild.id)
        val member = event.member ?: return
        val mentions = event.message.mentions.members

        if (mentions.isEmpty()) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.invalid_args", lang, "usage" to getFullUsage(event.guild.selfMember.user.name.lowercase() + "!")))
            ).queue()
            return
        }

        val target = mentions.first()
        if (target.id == event.author.id) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("mod.ban.self", lang))
            ).queue()
            return
        }

        if (!target.bannable) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.bot_no_permission", lang))
            ).queue()
            return
        }

        val reason = args.replace(Regex("<@!?\\d+>"), "").trim()
            .ifEmpty { "No reason provided" }

        target.ban(0, reason).queue {
            DatabaseManager.addWarning(target.id, event.guild.id, event.author.id, "BAN: $reason")
            event.channel.sendMessageEmbeds(
                EmbedUtils.moderationEmbed(
                    LocaleManager.t("mod.ban.title", lang),
                    LocaleManager.t("mod.ban.description", lang, "user" to target.user.asName)
                )
                    .addField("Reason", reason, false)
                    .addField("Moderator", event.author.asName, false)
                    .setThumbnail(target.user.effectiveAvatarUrl)
                    .build()
            ).queue()
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val lang = DatabaseManager.getGuildLanguage(event.guild?.id ?: "en")
        val target = event.getOption("user")?.asMember ?: return
        val reason = event.getOption("reason")?.asString ?: "No reason provided"

        if (target.id == event.user.id) {
            event.replyEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("mod.ban.self", lang))).setEphemeral(true).queue()
            return
        }

        if (!target.bannable) {
            event.replyEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("general.bot_no_permission", lang))).setEphemeral(true).queue()
            return
        }

        target.ban(0, reason).queue {
            DatabaseManager.addWarning(target.id, event.guild!!.id, event.user.id, "BAN: $reason")
            event.replyEmbeds(
                EmbedUtils.moderationEmbed(
                    LocaleManager.t("mod.ban.title", lang),
                    LocaleManager.t("mod.ban.description", lang, "user" to target.user.asName)
                )
                    .addField("Reason", reason, false)
                    .addField("Moderator", event.user.asName, false)
                    .setThumbnail(target.user.effectiveAvatarUrl)
                    .build()
            ).queue()
        }
    }
}
