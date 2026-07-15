package com.github.futabot.commands.giveaway

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class GiveawayRerollCommand : Command() {
    override val name = "giveawayreroll"
    override val description = "Reroll a giveaway to pick a new winner"
    override val category = CommandCategory.GIVEAWAY
    override val aliases = listOf("reroll", "sortear")
    override val usage = "<message_id>"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("MANAGE_SERVER")
    override val options = listOf(
        OptionData(OptionType.STRING, "message-id", "The message ID of the giveaway", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val messageId = args.trim()

        if (messageId.isEmpty() || !messageId.matches(Regex("\\d+"))) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Please provide a valid message ID!")).queue()
            return
        }

        event.channel.retrieveMessageById(messageId).queue({ msg ->
            msg.retrieveReactionUsers("\uD83C\uDF89").queue { users ->
                val validUsers = users.filter { !it.isBot }

                if (validUsers.isEmpty()) {
                    event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("No valid entries found!")).queue()
                    return@queue
                }

                val winner = validUsers.random()
                event.channel.sendMessageEmbeds(
                    EmbedUtils.successEmbed("**New winner:** ${winner.asMention}!")
                ).queue()
            }
        }, {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Could not find the giveaway message!")).queue()
        })
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val messageId = event.getOption("message-id")?.asString ?: return

        event.guild?.retrieveMessageById(messageId)?.queue({ msg ->
            msg.retrieveReactionUsers("\uD83C\uDF89").queue { users ->
                val validUsers = users.filter { !it.isBot }
                if (validUsers.isEmpty()) {
                    event.replyEmbeds(EmbedUtils.errorEmbed("No valid entries!")).setEphemeral(true).queue()
                    return@queue
                }
                val winner = validUsers.random()
                event.replyEmbeds(EmbedUtils.successEmbed("**New winner:** ${winner.asMention}!")).queue()
            }
        }, {
            event.replyEmbeds(EmbedUtils.errorEmbed("Message not found!")).setEphemeral(true).queue()
        })
    }
}
