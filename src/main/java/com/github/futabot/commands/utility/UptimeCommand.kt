package com.github.futabot.commands.utility

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.futabaBot
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.TimeUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class UptimeCommand : Command() {
    override val name = "uptime"
    override val description = "Check the bot's uptime"
    override val category = CommandCategory.UTILITY
    override val aliases = listOf("tempoativo", "runtime")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val uptime = TimeUtils.formatUptime(System.currentTimeMillis() - futabaBot.getStartTime())
        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\u23F1 Uptime",
                description = "**$uptime**",
                color = EmbedUtils.SUCCESS_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val uptime = TimeUtils.formatUptime(System.currentTimeMillis() - futabaBot.getStartTime())
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\u23F1 Uptime",
                description = "**$uptime**",
                color = EmbedUtils.SUCCESS_COLOR
            ).build()
        ).queue()
    }
}
