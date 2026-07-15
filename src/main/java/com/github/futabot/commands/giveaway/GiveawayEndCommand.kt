package com.github.futabot.commands.giveaway

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class GiveawayEndCommand : Command() {
    override val name = "giveawayend"
    override val description = "End a giveaway early"
    override val category = CommandCategory.GIVEAWAY
    override val aliases = listOf("endsorteio", "giveaway end")
    override val usage = "<message_id>"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("MANAGE_SERVER")
    override val options = listOf(
        OptionData(OptionType.STRING, "message-id", "The message ID of the giveaway", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(event.guild.id)
        val messageId = args.trim()

        if (messageId.isEmpty() || !messageId.matches(Regex("\\d+"))) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Please provide a valid message ID!")).queue()
            return
        }

        val activeGiveaways = DatabaseManager.getActiveGiveaways()
        val giveaway = activeGiveaways.find { it["message_id"] == messageId }

        if (giveaway == null) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("giveaway.already_ended", lang))).queue()
            return
        }

        // End the giveaway
        DatabaseManager.endGiveaway(messageId)

        event.channel.retrieveMessageById(messageId).queue({ msg ->
            val reactions = msg.reactions.firstOrNull { it.reactionEmote.name == "\uD83C\uDF89" }
            val count = reactions?.count?.minus(1) ?: 0

            if (count <= 0) {
                msg.editMessageEmbeds(EmbedUtils.giveawayEndEmbed(giveaway["prize"] ?: "???", "")).queue()
            } else {
                val winnerCount = giveaway["winner_count"]?.toIntOrNull() ?: 1
                val winners = mutableListOf<String>()

                msg.retrieveReactionUsers("\uD83C\uDF89").queue { users ->
                    val validUsers = users.filter { !it.isBot }.take(winnerCount)
                    winners.addAll(validUsers.map { it.asMention })

                    msg.editMessageEmbeds(
                        EmbedUtils.giveawayEndEmbed(
                            giveaway["prize"] ?: "???",
                            if (winners.isNotEmpty()) winners.joinToString(", ") else ""
                        )
                    ).queue()
                }
            }
        }, {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Could not find the giveaway message!")).queue()
        })
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val messageId = event.getOption("message-id")?.asString ?: return
        DatabaseManager.endGiveaway(messageId)
        event.replyEmbeds(EmbedUtils.successEmbed(LocaleManager.t("giveaway.ended_success", "en"))).queue()
    }
}
