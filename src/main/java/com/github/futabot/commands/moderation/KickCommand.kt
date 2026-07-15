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

class KickCommand : Command() {
    override val name = "kick"
    override val description = "Kick a user from the server"
    override val category = CommandCategory.MODERATION
    override val aliases = listOf("expulsar", "chutar")
    override val usage = "<@user> [reason]"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("KICK_MEMBERS")
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user to kick", true),
        OptionData(OptionType.STRING, "reason", "Reason for the kick")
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
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("mod.kick.self", lang))).queue()
            return
        }

        if (!target.kickable) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("general.bot_no_permission", lang))).queue()
            return
        }

        val reason = args.replace(Regex("<@!?\\d+>"), "").trim().ifEmpty { "No reason provided" }

        target.kick(reason).queue {
            DatabaseManager.addWarning(target.id, event.guild.id, event.author.id, "KICK: $reason")
            event.channel.sendMessageEmbeds(
                EmbedUtils.moderationEmbed(
                    LocaleManager.t("mod.kick.title", lang),
                    LocaleManager.t("mod.kick.success", lang, "user" to target.user.asName)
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
            event.replyEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("mod.kick.self", lang))).setEphemeral(true).queue()
            return
        }

        if (!target.kickable) {
            event.replyEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("general.bot_no_permission", lang))).setEphemeral(true).queue()
            return
        }

        target.kick(reason).queue {
            DatabaseManager.addWarning(target.id, event.guild!!.id, event.user.id, "KICK: $reason")
            event.replyEmbeds(
                EmbedUtils.moderationEmbed(
                    LocaleManager.t("mod.kick.title", lang),
                    LocaleManager.t("mod.kick.success", lang, "user" to target.user.asName)
                )
                    .addField("Reason", reason, false)
                    .addField("Moderator", event.user.asName, false)
                    .build()
            ).queue()
        }
    }
}
