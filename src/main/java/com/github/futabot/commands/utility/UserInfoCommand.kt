package com.github.futabot.commands.utility

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData
import java.time.format.DateTimeFormatter

class UserInfoCommand : Command() {
    override val name = "userinfo"
    override val description = "Get information about a user"
    override val category = CommandCategory.UTILITY
    override val aliases = listOf("user", "whois", "usuario")
    override val usage = "[@user]"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user to get info about")
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(if (event.isFromGuild) event.guild.id else "en")
        val target = event.message.mentions.users.firstOrNull() ?: event.author

        val embed = EmbedUtils.defaultEmbed(
            title = "\uD83D\uDC64 ${LocaleManager.t("utility.userinfo.title", lang)} - ${target.asName}",
            color = EmbedUtils.INFO_COLOR
        )
            .setThumbnail(target.effectiveAvatarUrl)
            .addField("Username", target.asName, true)
            .addField("ID", target.id, true)
            .addField("Account Created", target.timeCreated.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")), true)
            .addField("Bot?", if (target.isBot) "Yes" else "No", true)

        if (event.isFromGuild) {
            val member = event.guild.getMemberById(target.id)
            if (member != null) {
                embed.addField("Joined", member.timeJoined.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")), true)
                embed.addField("Roles", member.roles.joinToString(", ") { it.asMention }.ifEmpty { "None" }, false)
                embed.addField("Nickname", member.effectiveName, true)
            }
        }

        event.channel.sendMessageEmbeds(embed.build()).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val target = event.getOption("user")?.user ?: event.user
        val member = event.guild?.getMemberById(target.id)

        val embed = EmbedUtils.defaultEmbed(
            title = "\uD83D\uDC64 User Info - ${target.asName}",
            color = EmbedUtils.INFO_COLOR
        )
            .setThumbnail(target.effectiveAvatarUrl)
            .addField("ID", target.id, true)
            .addField("Created", target.timeCreated.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")), true)

        if (member != null) {
            embed.addField("Joined", member.timeJoined.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")), true)
            embed.addField("Roles", member.roles.size.toString(), true)
        }

        event.replyEmbeds(embed.build()).queue()
    }
}
