package com.github.futabot.commands.`fun`

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.RandomUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class CoinFlipCommand : Command() {
    override val name = "coinflip"
    override val description = "Flip a coin!"
    override val category = CommandCategory.FUN
    override val aliases = listOf("moeda", "cara", "coroa")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val result = if (RandomUtils.coinFlip()) "\uD83E\uDE99 Heads" else "\uD83E\uDE99 Tails"
        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83E\uDE99 Coin Flip",
                description = "**$result**!",
                color = EmbedUtils.FUTABA_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val result = if (RandomUtils.coinFlip()) "Heads" else "Tails"
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83E\uDE99 Coin Flip",
                description = "**$result**!"
            ).build()
        ).queue()
    }
}
