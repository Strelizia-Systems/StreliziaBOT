package com.github.futabot.commands.owner

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class DMCommand : Command() {
    override val name = "dm"
    override val description = "Send a DM to a user (owner only)"
    override val category = CommandCategory.OWNER
    override val aliases = listOf("mensagem", "privado")
    override val usage = "<@user> <message>"
    override val ownerOnly = true
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.USER, "user", "User to DM", true),
        OptionData(OptionType.STRING, "message", "Message to send", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val parts = args.split("\\s+".toRegex(), limit = 2)
        if (parts.size < 2) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Usage: f!dm <@user> <message>")).queue()
            return
        }

        val target = event.message.mentions.users.firstOrNull()
        if (target == null) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Please mention a user!")).queue()
            return
        }

        val message = parts[1].replace(Regex("<@!?\\d+>"), "").trim()

        target.openPrivateChannel().queue({ channel ->
            channel.sendMessage(message).queue({
                event.channel.sendMessageEmbeds(
                    EmbedUtils.ownerEmbed(
                        "DM Sent",
                        LocaleManager.t("owner.dm.success", "en", "user" to target.asName)
                    ).build()
                ).queue()
            }, {
                event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Failed to send DM!")).queue()
            })
        }, {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Could not open DM channel!")).queue()
        })
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val target = event.getOption("user")?.user ?: return
        val message = event.getOption("message")?.asString ?: return

        target.openPrivateChannel().queue({ channel ->
            channel.sendMessage(message).queue({
                event.replyEmbeds(EmbedUtils.ownerEmbed("DM Sent", "Message sent to **${target.asName}**!")).setEphemeral(true).queue()
            }, {
                event.replyEmbeds(EmbedUtils.errorEmbed("Failed!")).setEphemeral(true).queue()
            })
        }, {
            event.replyEmbeds(EmbedUtils.errorEmbed("Could not open DM!")).setEphemeral(true).queue()
        })
    }
}
