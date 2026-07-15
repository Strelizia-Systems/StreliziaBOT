package com.github.futabot.commands.owner

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.futabaBot
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.TimeUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class StatsCommand : Command() {
    override val name = "botstats"
    override val description = "Show bot statistics (owner only)"
    override val category = CommandCategory.OWNER
    override val aliases = listOf("stats", "estatisticas", "info")
    override val usage = ""
    override val ownerOnly = true
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val jda = event.jda
        val runtime = Runtime.getRuntime()
        val usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
        val maxMemory = runtime.maxMemory() / (1024 * 1024)
        val uptime = TimeUtils.formatUptime(System.currentTimeMillis() - futabaBot.getStartTime())

        event.channel.sendMessageEmbeds(
            EmbedUtils.ownerEmbed(
                LocaleManager.t("owner.stats.title", "en"),
                buildString {
                    append("\uD83C\uDFE0 **Servers:** ${jda.guilds.size}\n")
                    append("\uD83D\uDC65 **Users:** ${jda.users.size}\n")
                    append("\uD83D\uDCAC **Channels:** ${jda.channels.size}\n")
                    append("\uD83C\uDFAE **Commands:** ${futabaBot.commandHandler.getAllCommands().size}\n")
                    append("\u23F1 **Uptime:** $uptime\n")
                    append("\uD83D\uDCCA **Memory:** ${usedMemory}MB / ${maxMemory}MB\n")
                    append("\uD83D\uDD17 **JDA Version:** ${jda.version}\n")
                    append("\uD83D\uDD27 **Kotlin:** ${KotlinVersion.CURRENT}")
                }
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val jda = event.jda
        val runtime = Runtime.getRuntime()
        val usedMemory = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024)
        val maxMemory = runtime.maxMemory() / (1024 * 1024)
        val uptime = TimeUtils.formatUptime(System.currentTimeMillis() - futabaBot.getStartTime())

        event.replyEmbeds(
            EmbedUtils.ownerEmbed(
                "Bot Statistics",
                buildString {
                    append("\uD83C\uDFE0 **Servers:** ${jda.guilds.size}\n")
                    append("\uD83D\uDC65 **Users:** ${jda.users.size}\n")
                    append("\u23F1 **Uptime:** $uptime\n")
                    append("\uD83D\uDCCA **Memory:** ${usedMemory}MB / ${maxMemory}MB\n")
                }
            ).build()
        ).setEphemeral(true).queue()
    }
}
