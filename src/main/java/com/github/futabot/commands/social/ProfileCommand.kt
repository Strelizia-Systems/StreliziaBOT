package com.github.futabot.commands.social

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class ProfileCommand : Command() {
    override val name = "profile"
    override val description = "View your or someone else's profile"
    override val category = CommandCategory.SOCIAL
    override val aliases = listOf("perfil", "rank")
    override val usage = "[@user]"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user to view")
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val target = event.message.mentions.users.firstOrNull() ?: event.author
        val guildId = if (event.isFromGuild) event.guild.id else "dm"
        val (xp, level, messages) = DatabaseManager.getLevel(target.id, guildId)
        val reputation = DatabaseManager.getReputation(target.id)
        val coins = DatabaseManager.getCoins(target.id)
        val neededXp = (50 * (level + 1) * (level + 1)) + (50 * (level + 1))

        event.channel.sendMessageEmbeds(
            EmbedUtils.profileEmbed(
                username = target.asName,
                avatarUrl = target.effectiveAvatarUrl,
                level = level,
                xp = xp,
                neededXp = neededXp,
                reputation = reputation,
                coins = coins,
                messageCount = messages
            )
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val target = event.getOption("user")?.user ?: event.user
        val guildId = event.guild?.id ?: "dm"
        val (xp, level, messages) = DatabaseManager.getLevel(target.id, guildId)
        val reputation = DatabaseManager.getReputation(target.id)
        val coins = DatabaseManager.getCoins(target.id)
        val neededXp = (50 * (level + 1) * (level + 1)) + (50 * (level + 1))

        event.replyEmbeds(
            EmbedUtils.profileEmbed(
                username = target.asName,
                avatarUrl = target.effectiveAvatarUrl,
                level = level,
                xp = xp,
                neededXp = neededXp,
                reputation = reputation,
                coins = coins,
                messageCount = messages
            )
        ).queue()
    }
}
