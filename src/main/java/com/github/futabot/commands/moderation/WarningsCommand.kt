package com.github.futabot.commands.moderation

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class WarningsCommand : Command() {
    override val name = "warnings"
    override val description = "Check warnings for a user"
    override val category = CommandCategory.MODERATION
    override val aliases = listOf("warns", "warnlist")
    override val usage = "<@user>"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("MODERATE_MEMBERS")
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user to check", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val mentions = event.message.mentions.members
        if (mentions.isEmpty()) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed("Please mention a user!")
            ).queue()
            return
        }

        val target = mentions.first()
        val count = DatabaseManager.getWarnings(target.id, event.guild.id)
        val details = DatabaseManager.getWarningDetails(target.id, event.guild.id)

        val embed = EmbedUtils.defaultEmbed(
            title = "\u26A0\uFE0F Warnings for ${target.user.asName}",
            description = "Total warnings: **$count**"
        ).setThumbnail(target.user.effectiveAvatarUrl)

        details.take(10).forEachIndexed { index, detail ->
            embed.addField(
                "Warning #${index + 1}",
                "Reason: ${detail["reason"]}\nBy: <@${detail["moderator"]}>\nDate: ${detail["date"]}",
                false
            )
        }

        event.channel.sendMessageEmbeds(embed.build()).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val target = event.getOption("user")?.asMember ?: return
        val count = DatabaseManager.getWarnings(target.id, event.guild!!.id)

        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\u26A0\uFE0F Warnings for ${target.user.asName}",
                description = "Total warnings: **$count**"
            ).setThumbnail(target.user.effectiveAvatarUrl).build()
        ).queue()
    }
}
