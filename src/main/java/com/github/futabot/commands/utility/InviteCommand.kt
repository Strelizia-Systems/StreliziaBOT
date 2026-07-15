package com.github.futabot.commands.utility

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class InviteCommand : Command() {
    override val name = "invite"
    override val description = "Get the bot's invite link"
    override val category = CommandCategory.UTILITY
    override val aliases = listOf("convidar", "convite", "add")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(if (event.isFromGuild) event.guild.id else "en")
        val inviteUrl = "https://discord.com/oauth2/authorize?client_id=${event.jda.selfUser.id}&permissions=8&scope=bot%20applications.commands"

        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDD17 ${LocaleManager.t("utility.invite.title", lang)}",
                description = LocaleManager.t("utility.invite.description", lang, "url" to inviteUrl),
                color = EmbedUtils.SUCCESS_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val inviteUrl = "https://discord.com/oauth2/authorize?client_id=${event.jda.selfUser.id}&permissions=8&scope=bot%20applications.commands"
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDD17 Invite FutabaBOT",
                description = "[Invite Me]($inviteUrl)",
                color = EmbedUtils.SUCCESS_COLOR
            ).build()
        ).queue()
    }
}
