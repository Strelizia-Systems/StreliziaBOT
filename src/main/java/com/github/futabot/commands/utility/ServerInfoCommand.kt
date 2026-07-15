package com.github.futabot.commands.utility

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import java.time.format.DateTimeFormatter

class ServerInfoCommand : Command() {
    override val name = "serverinfo"
    override val description = "Get information about the server"
    override val category = CommandCategory.UTILITY
    override val aliases = listOf("server", "servidor", "guildinfo")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = true

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val guild = event.guild
        val lang = DatabaseManager.getGuildLanguage(guild.id)

        val textChannels = guild.textChannels.size
        val voiceChannels = guild.voiceChannels.size
        val categories = guild.categories.size
        val roles = guild.roles.size
        val emojis = guild.emojis.size
        val boostCount = guild.boostCount
        val boostTier = guild.boostTier.key

        val embed = EmbedUtils.defaultEmbed(
            title = "\uD83C\uDFE0 ${LocaleManager.t("utility.serverinfo.title", lang)} - ${guild.name}",
            color = EmbedUtils.INFO_COLOR
        )
            .setThumbnail(guild.iconUrl)
            .addField("Owner", guild.owner?.user?.asName ?: "Unknown", true)
            .addField("Created", guild.timeCreated.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")), true)
            .addField("Members", "${guild.memberCount}", true)
            .addField("Text Channels", "$textChannels", true)
            .addField("Voice Channels", "$voiceChannels", true)
            .addField("Categories", "$categories", true)
            .addField("Roles", "$roles", true)
            .addField("Emojis", "$emojis", true)
            .addField("Boosts", "$boostCount (Tier $boostTier)", true)
            .addField("Verification", guild.verificationLevel.name, true)
            .setFooter("Server ID: ${guild.id}")

        if (guild.iconUrl != null) embed.setThumbnail(guild.iconUrl)

        event.channel.sendMessageEmbeds(embed.build()).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val guild = event.guild ?: return
        val embed = EmbedUtils.defaultEmbed(
            title = "\uD83C\uDFE0 ${guild.name}",
            color = EmbedUtils.INFO_COLOR
        )
            .addField("Owner", guild.owner?.user?.asName ?: "Unknown", true)
            .addField("Members", "${guild.memberCount}", true)
            .addField("Channels", "${guild.textChannels.size + guild.voiceChannels.size}", true)
            .addField("Boosts", "${guild.boostCount}", true)
            .setFooter("Server ID: ${guild.id}")

        if (guild.iconUrl != null) embed.setThumbnail(guild.iconUrl)
        event.replyEmbeds(embed.build()).queue()
    }
}
