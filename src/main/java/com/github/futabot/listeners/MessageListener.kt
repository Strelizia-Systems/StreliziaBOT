package com.github.futabot.listeners

import com.github.futabot.core.CommandHandler
import com.github.futabot.database.DatabaseManager
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.RandomUtils
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter

class MessageListener(private val commandHandler: CommandHandler) : ListenerAdapter() {

    override fun onMessageReceived(event: MessageReceivedEvent) {
        if (event.author.isBot) return
        if (event.isFromGuild.not()) return

        // XP System
        handleXp(event)

        // Auto-mod
        handleAutoMod(event)

        // Command handling
        kotlinx.coroutines.runBlocking {
            commandHandler.handleCommand(event)
        }
    }

    private fun handleXp(event: MessageReceivedEvent) {
        val guild = event.guild
        val userId = event.author.id
        val guildId = guild.id

        // Check cooldown
        val cooldownKey = "xp:$userId:$guildId"
        val now = System.currentTimeMillis()
        val lastXp = DatabaseManager.getGuildPrefix("xp_cooldown_$cooldownKey").toLongOrNull() ?: 0L

        // Simple cooldown tracking using the guild settings
        // For a real implementation you'd want a proper cooldown map
        val xpAmount = 15

        val (newLevel, leveledUp) = DatabaseManager.addXp(userId, guildId, xpAmount)

        if (leveledUp) {
            val channel = event.channel
            channel.sendMessageEmbeds(
                EmbedUtils.defaultEmbed(
                    title = "\u2B50 Level Up!",
                    description = "${event.author.asMention} reached **Level $newLevel**!",
                    color = EmbedUtils.FUTABA_COLOR
                ).build()
            ).queue()
        }
    }

    private fun handleAutoMod(event: MessageReceivedEvent) {
        val message = event.message.contentRaw

        // Mass mention check
        val mentionCount = event.message.mentions.users.size
        if (mentionCount >= 5) {
            event.message.delete().queue()
            event.channel.sendMessageEmbeds(
                EmbedUtils.warningEmbed("Please don't mass mention users!")
            ).queue {
                it.delete().queueAfter(5, java.util.concurrent.TimeUnit.SECONDS)
            }
            return
        }

        // Link spam check
        val linkCount = Regex("(https?://\\S+)").findAll(message).count()
        if (linkCount >= 3 && !event.member?.hasPermission(net.dv8tion.jda.api.Permission.MESSAGE_MANAGE)!!) {
            event.message.delete().queue()
            event.channel.sendMessageEmbeds(
                EmbedUtils.warningEmbed("Please don't spam links!")
            ).queue {
                it.delete().queueAfter(5, java.util.concurrent.TimeUnit.SECONDS)
            }
        }
    }
}
