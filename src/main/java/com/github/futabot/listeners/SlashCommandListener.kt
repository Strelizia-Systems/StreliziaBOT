package com.github.futabot.listeners

import com.github.futabot.core.CommandHandler
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter

class SlashCommandListener(private val commandHandler: CommandHandler) : ListenerAdapter() {

    override fun onSlashCommandInteraction(event: SlashCommandInteractionEvent) {
        kotlinx.coroutines.runBlocking {
            commandHandler.handleSlashCommand(event)
        }
    }
}
