package com.github.futabot.core

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.build.OptionData

abstract class Command {
    abstract val name: String
    abstract val description: String
    abstract val category: CommandCategory
    abstract val aliases: List<String>
    abstract val usage: String
    abstract val ownerOnly: Boolean
    abstract val guildOnly: Boolean
    open val permissions: List<String> = emptyList()
    open val options: List<OptionData> = emptyList()
    open val subCommands: List<SubCommand> = emptyList()

    abstract suspend fun execute(event: MessageReceivedEvent, args: String)
    open suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        event.reply("This command doesn't support slash commands yet!").queue()
    }

    fun getFullUsage(prefix: String): String {
        return if (usage.isNotEmpty()) "$prefix$name $usage" else "$prefix$name"
    }
}

data class SubCommand(
    val name: String,
    val description: String,
    val usage: String = "",
    val options: List<OptionData> = emptyList()
)

enum class CommandCategory(val displayName: String, val emoji: String) {
    MODERATION("Moderation", "\uD83D\uDEE1\uFE0F"),
    FUN("Fun & Social", "\uD83C\uDFB6"),
    ANIME("Anime & Manga", "\uD83C\uDFF4"),
    UTILITY("Utility", "\uD83D\uDD27"),
    SOCIAL("Social & Profile", "\uD83D\uDC64"),
    GIVEAWAY("Giveaway", "\uD83C\uDF89"),
    OWNER("Owner Only", "\uD83D\uDD10"),
    BOT_INFO("Bot Info", "\u2139\uFE0F")
}
