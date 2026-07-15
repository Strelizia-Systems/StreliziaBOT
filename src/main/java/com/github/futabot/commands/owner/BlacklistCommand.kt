package com.github.futabot.commands.owner

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class BlacklistCommand : Command() {
    override val name = "blacklist"
    override val description = "Blacklist/unblacklist a user (owner only)"
    override val category = CommandCategory.OWNER
    override val aliases = listOf("bloquear", "unblock")
    override val usage = "<add|remove> <@user> [reason]"
    override val ownerOnly = true
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.STRING, "action", "add or remove", true),
        OptionData(OptionType.USER, "user", "The user", true),
        OptionData(OptionType.STRING, "reason", "Reason for blacklisting")
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val parts = args.split("\\s+".toRegex())
        if (parts.size < 2) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Usage: f!blacklist <add|remove> <@user> [reason]")).queue()
            return
        }

        val action = parts[0].lowercase()
        val target = event.message.mentions.users.firstOrNull()

        if (target == null) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Please mention a user!")).queue()
            return
        }

        when (action) {
            "add" -> {
                val reason = parts.drop(2).joinToString(" ").ifEmpty { null }
                DatabaseManager.blacklistUser(target.id, reason)
                event.channel.sendMessageEmbeds(
                    EmbedUtils.ownerEmbed(
                        "Blacklist",
                        LocaleManager.t("owner.blacklist.added", "en", "user" to target.asName)
                    ).build()
                ).queue()
            }
            "remove" -> {
                DatabaseManager.unblacklistUser(target.id)
                event.channel.sendMessageEmbeds(
                    EmbedUtils.ownerEmbed(
                        "Blacklist",
                        LocaleManager.t("owner.blacklist.removed", "en", "user" to target.asName)
                    ).build()
                ).queue()
            }
            else -> {
                event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Invalid action! Use `add` or `remove`.")).queue()
            }
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val action = event.getOption("action")?.asString ?: return
        val target = event.getOption("user")?.user ?: return

        when (action.lowercase()) {
            "add" -> {
                val reason = event.getOption("reason")?.asString
                DatabaseManager.blacklistUser(target.id, reason)
                event.replyEmbeds(EmbedUtils.ownerEmbed("Blacklist", "**${target.asName}** has been blacklisted.")).setEphemeral(true).queue()
            }
            "remove" -> {
                DatabaseManager.unblacklistUser(target.id)
                event.replyEmbeds(EmbedUtils.ownerEmbed("Blacklist", "**${target.asName}** has been unblacklisted.")).setEphemeral(true).queue()
            }
        }
    }
}
