package com.github.futabot.commands.owner

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class ReloadCommand : Command() {
    override val name = "reload"
    override val description = "Reload the bot configuration"
    override val category = CommandCategory.OWNER
    override val aliases = listOf("recarregar", "rl")
    override val usage = ""
    override val ownerOnly = true
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        try {
            LocaleManager.load("en")
            event.channel.sendMessageEmbeds(
                EmbedUtils.ownerEmbed(
                    "Reload",
                    LocaleManager.t("owner.reload.success", "en")
                ).build()
            ).queue()
        } catch (e: Exception) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Failed to reload: ${e.message}")).queue()
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        LocaleManager.load("en")
        event.replyEmbeds(EmbedUtils.ownerEmbed("Reload", "Configuration reloaded!")).setEphemeral(true).queue()
    }
}
