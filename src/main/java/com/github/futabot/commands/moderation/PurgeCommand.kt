package com.github.futabot.commands.moderation

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class PurgeCommand : Command() {
    override val name = "purge"
    override val description = "Delete multiple messages from a channel"
    override val category = CommandCategory.MODERATION
    override val aliases = listOf("clear", "limpar", "delete")
    override val usage = "<amount>"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("MESSAGE_MANAGE")
    override val options = listOf(
        OptionData(OptionType.INTEGER, "amount", "Number of messages to delete (1-100)", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(event.guild.id)
        val amount = args.trim().toIntOrNull()

        if (amount == null || amount !in 1..100) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.invalid_args", lang, "usage" to "${event.guild.selfMember.user.name.lowercase()}!purge <1-100>"))
            ).queue()
            return
        }

        event.channel.purgeMessages(amount + 1).queue { deleted ->
            event.channel.sendMessageEmbeds(
                EmbedUtils.successEmbed(
                    LocaleManager.t("mod.purge.success", lang, "count" to "${deleted.size}")
                )
            ).queue { msg ->
                msg.delete().queueAfter(5, java.util.concurrent.TimeUnit.SECONDS)
            }
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val lang = DatabaseManager.getGuildLanguage(event.guild?.id ?: "en")
        val amount = event.getOption("amount")?.asLong?.toInt() ?: return

        if (amount !in 1..100) {
            event.replyEmbeds(EmbedUtils.errorEmbed("Amount must be between 1 and 100!")).setEphemeral(true).queue()
            return
        }

        event.channel.purgeMessages(amount.toLong()).queue { deleted ->
            event.replyEmbeds(
                EmbedUtils.successEmbed(
                    LocaleManager.t("mod.purge.success", lang, "count" to "${deleted.size}")
                )
            ).queue()
        }
    }
}
