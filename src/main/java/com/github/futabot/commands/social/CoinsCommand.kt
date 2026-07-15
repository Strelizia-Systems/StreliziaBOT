package com.github.futabot.commands.social

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class CoinsCommand : Command() {
    override val name = "coins"
    override val description = "Check your coin balance"
    override val category = CommandCategory.SOCIAL
    override val aliases = listOf("moedas", "balance", "saldo")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val coins = DatabaseManager.getCoins(event.author.id)
        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83E\uDE99 Coins",
                description = "You have **$coins** coins!",
                color = EmbedUtils.FUTABA_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val coins = DatabaseManager.getCoins(event.user.id)
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83E\uDE99 Coins",
                description = "You have **$coins** coins!"
            ).build()
        ).queue()
    }
}
