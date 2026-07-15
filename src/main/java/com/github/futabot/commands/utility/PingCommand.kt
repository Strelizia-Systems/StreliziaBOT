package com.github.futabot.commands.utility

import com.github.futabot.futabaBot
import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.TimeUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class PingCommand : Command() {
    override val name = "ping"
    override val description = "Check the bot's latency"
    override val category = CommandCategory.UTILITY
    override val aliases = listOf("latencia", "latency")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val jda = event.jda
        val latency = jda.restPing.complete()
        val wsPing = jda.gatewayPing
        val uptime = TimeUtils.formatUptime(System.currentTimeMillis() - futabaBot.getStartTime())

        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDFD3 Pong!",
                description = buildString {
                    append("**Bot Latency:** `${latency}ms`\n")
                    append("**WebSocket:** `${wsPing}ms`\n")
                    append("**Uptime:** `$uptime`\n")
                    append("**Guilds:** `${jda.guilds.size}`\n")
                    append("**Users:** `${jda.users.size}`")
                },
                color = EmbedUtils.SUCCESS_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val jda = event.jda
        val latency = jda.restPing.complete()
        val wsPing = jda.gatewayPing
        val uptime = TimeUtils.formatUptime(System.currentTimeMillis() - futabaBot.getStartTime())

        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDFD3 Pong!",
                description = "**Bot Latency:** `${latency}ms`\n**WebSocket:** `${wsPing}ms`\n**Uptime:** `$uptime`",
                color = EmbedUtils.SUCCESS_COLOR
            ).build()
        ).queue()
    }
}
