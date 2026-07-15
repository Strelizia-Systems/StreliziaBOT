package com.github.futabot.commands.utility

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class AvatarCommand : Command() {
    override val name = "avatar"
    override val description = "Get a user's avatar"
    override val category = CommandCategory.UTILITY
    override val aliases = listOf("av", "pfp", "foto")
    override val usage = "[@user]"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user")
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val target = event.message.mentions.users.firstOrNull() ?: event.author

        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDDBC ${target.asName}'s Avatar",
                color = EmbedUtils.FUTABA_COLOR
            )
                .setImage(target.effectiveAvatarUrl + "?size=1024")
                .build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val target = event.getOption("user")?.user ?: event.user
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDDBC ${target.asName}'s Avatar",
                color = EmbedUtils.FUTABA_COLOR
            )
                .setImage(target.effectiveAvatarUrl + "?size=1024")
                .build()
        ).queue()
    }
}
