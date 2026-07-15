package com.github.futabot.commands.`fun`

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.RandomUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class RoleplayCommand : Command() {
    override val name = "hug"
    override val description = "Hug someone!"
    override val category = CommandCategory.FUN
    override val aliases = listOf("abraçar", "abraçar")
    override val usage = "<@user>"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user to hug", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(if (event.isFromGuild) event.guild.id else "en")
        val mentions = event.message.mentions.members

        if (mentions.isEmpty()) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Please mention a user to hug!")).queue()
            return
        }

        val target = mentions.first()
        val emoji = RandomUtils.randomFrom(listOf("\uD83E\uDD17", "\uD83E\uDD1C", "\uD83D\uDC9A", "\uD83D\uDC9B"))

        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "$emoji Hug",
                description = "${event.author.asMention} hugs ${target.asMention}! $emoji",
                color = EmbedUtils.FUTABA_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val target = event.getOption("user")?.asUser ?: return
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83E\uDD17 Hug",
                description = "${event.user.asMention} hugs ${target.asMention}! \uD83E\uDD17"
            ).build()
        ).queue()
    }
}
