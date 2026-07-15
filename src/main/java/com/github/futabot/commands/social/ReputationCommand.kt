package com.github.futabot.commands.social

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class ReputationCommand : Command() {
    override val name = "rep"
    override val description = "Give a reputation point to a user"
    override val category = CommandCategory.SOCIAL
    override val aliases = listOf("reputação", "reputation")
    override val usage = "<@user>"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user to give reputation to", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(if (event.isFromGuild) event.guild.id else "en")
        val mentions = event.message.mentions.users

        if (mentions.isEmpty()) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Please mention a user!")).queue()
            return
        }

        val target = mentions.first()
        if (target.id == event.author.id) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("social.reputation.self", lang))).queue()
            return
        }

        val success = DatabaseManager.addReputation(target.id, event.author.id)
        if (success) {
            val rep = DatabaseManager.getReputation(target.id)
            event.channel.sendMessageEmbeds(
                EmbedUtils.defaultEmbed(
                    title = "\u2B50 Reputation",
                    description = LocaleManager.t("social.reputation.given", lang, "user" to target.asName),
                    color = EmbedUtils.SUCCESS_COLOR
                )
                    .addField("New Rep", "$rep", true)
                    .build()
            ).queue()
        } else {
            event.channel.sendMessageEmbeds(
                EmbedUtils.warningEmbed(LocaleManager.t("social.reputation.cooldown", lang, "time" to "1 hour"))
            ).queue()
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val target = event.getOption("user")?.user ?: return

        if (target.id == event.user.id) {
            event.replyEmbeds(EmbedUtils.errorEmbed("You can't give reputation to yourself!")).setEphemeral(true).queue()
            return
        }

        val success = DatabaseManager.addReputation(target.id, event.user.id)
        if (success) {
            event.replyEmbeds(
                EmbedUtils.successEmbed("You gave a reputation point to **${target.asName}**!")
            ).queue()
        } else {
            event.replyEmbeds(EmbedUtils.warningEmbed("You already gave a rep recently! Try again in 1 hour.")).setEphemeral(true).queue()
        }
    }
}
