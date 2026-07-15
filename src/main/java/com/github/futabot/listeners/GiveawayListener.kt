package com.github.futabot.listeners

import com.github.futabot.database.DatabaseManager
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.RandomUtils
import net.dv8tion.jda.api.events.interaction.component.ButtonInteractionEvent
import net.dv8tion.jda.api.events.message.react.MessageReactionAddEvent
import net.dv8tion.jda.api.events.message.react.MessageReactionRemoveEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter

class GiveawayListener : ListenerAdapter() {

    override fun onMessageReactionAdd(event: MessageReactionAddEvent) {
        if (event.user?.isBot == true) return
        if (event.reactionEmote.name != "\uD83C\uDF89") return

        val giveaway = DatabaseManager.getActiveGiveaways().find { it["message_id"] == event.messageId }
        if (giveaway != null) {
            // User entered the giveaway
        }
    }

    override fun onMessageReactionRemove(event: MessageReactionRemoveEvent) {
        if (event.user?.isBot == true) return
        if (event.reactionEmote.name != "\uD83C\uDF89") return

        val giveaway = DatabaseManager.getActiveGiveaways().find { it["message_id"] == event.messageId }
        if (giveaway != null) {
            // User left the giveaway
        }
    }

    override fun onButtonInteraction(event: ButtonInteractionEvent) {
        if (event.buttonId.startsWith("giveaway_enter_")) {
            val giveawayId = event.buttonId.removePrefix("giveaway_enter_")
            val giveaway = DatabaseManager.getActiveGiveaways().find { it["message_id"] == giveawayId }

            if (giveaway != null) {
                event.reply("You entered the giveaway for **${giveaway["prize"]}**!")
                    .setEphemeral(true).queue()
            }
        }
    }
}
