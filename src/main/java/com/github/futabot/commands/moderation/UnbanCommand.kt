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

class UnbanCommand : Command() {
    override val name = "unban"
    override val description = "Unban a user from the server"
    override val category = CommandCategory.MODERATION
    override val aliases = listOf("desbanir")
    override val usage = "<user_id>"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("BAN_MEMBERS")
    override val options = listOf(
        OptionData(OptionType.STRING, "user-id", "The ID of the user to unban", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(event.guild.id)
        val userId = args.trim()

        if (userId.isEmpty() || !userId.matches(Regex("\\d+"))) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.invalid_args", lang, "usage" to getFullUsage(event.guild.selfMember.user.name.lowercase() + "!")))
            ).queue()
            return
        }

        event.guild.unban(userId).queue({
            event.channel.sendMessageEmbeds(
                EmbedUtils.successEmbed("User `$userId` has been unbanned.")
            ).queue()
        }, {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed("Could not unban user. They may not be banned.")
            ).queue()
        })
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val userId = event.getOption("user-id")?.asString ?: return
        val guild = event.guild ?: return

        guild.unban(userId).queue({
            event.replyEmbeds(EmbedUtils.successEmbed("User `$userId` has been unbanned.")).queue()
        }, {
            event.replyEmbeds(EmbedUtils.errorEmbed("Could not unban user.")).setEphemeral(true).queue()
        })
    }
}
