package com.github.futabot.commands.owner

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class SayCommand : Command() {
    override val name = "say"
    override val description = "Make the bot say something (owner only)"
    override val category = CommandCategory.OWNER
    override val aliases = listOf("falar", "dizer")
    override val usage = "<channel_id> <message>"
    override val ownerOnly = true
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.CHANNEL, "channel", "Channel to send to", true),
        OptionData(OptionType.STRING, "message", "Message to send", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val parts = args.split("\\s+".toRegex(), limit = 2)
        if (parts.size < 2) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Usage: f!say <channel_id> <message>")).queue()
            return
        }

        val channelId = parts[0].replace("<#", "").replace(">", "")
        val message = parts[1]

        event.jda.getTextChannelById(channelId)?.sendMessage(message)?.queue({
            event.channel.sendMessageEmbeds(EmbedUtils.ownerEmbed("Say", LocaleManager.t("owner.say.success", "en"))).queue()
        }, {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Failed to send message!")).queue()
        })
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val channel = event.getOption("channel")?.asChannel?.asTextChannel() ?: return
        val message = event.getOption("message")?.asString ?: return

        channel.sendMessage(message).queue({
            event.replyEmbeds(EmbedUtils.ownerEmbed("Say", "Message sent!")).setEphemeral(true).queue()
        }, {
            event.replyEmbeds(EmbedUtils.errorEmbed("Failed!")).setEphemeral(true).queue()
        })
    }
}
