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
import java.time.Duration

class SlowmodeCommand : Command() {
    override val name = "slowmode"
    override val description = "Set slowmode for a channel"
    override val category = CommandCategory.MODERATION
    override val aliases = listOf("lentidao")
    override val usage = "<seconds> (0 to disable)"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("MANAGE_CHANNEL")
    override val options = listOf(
        OptionData(OptionType.INTEGER, "seconds", "Slowmode duration in seconds (0 to disable)", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(event.guild.id)
        val seconds = args.trim().toIntOrNull()

        if (seconds == null || seconds < 0 || seconds > 21600) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed("Please provide a valid number of seconds (0-21600).")
            ).queue()
            return
        }

        event.channel.manager.setSlowmode(Duration.ofSeconds(seconds.toLong())).queue {
            if (seconds == 0) {
                event.channel.sendMessageEmbeds(
                    EmbedUtils.successEmbed(LocaleManager.t("mod.slowmode.disabled", lang))
                ).queue()
            } else {
                event.channel.sendMessageEmbeds(
                    EmbedUtils.successEmbed(LocaleManager.t("mod.slowmode.success", lang, "duration" to "$seconds"))
                ).queue()
            }
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val lang = DatabaseManager.getGuildLanguage(event.guild?.id ?: "en")
        val seconds = event.getOption("seconds")?.asLong?.toInt() ?: return

        if (seconds < 0 || seconds > 21600) {
            event.replyEmbeds(EmbedUtils.errorEmbed("Seconds must be between 0 and 21600!")).setEphemeral(true).queue()
            return
        }

        event.channel.manager.setSlowmode(Duration.ofSeconds(seconds.toLong())).queue {
            if (seconds == 0) {
                event.replyEmbeds(EmbedUtils.successEmbed(LocaleManager.t("mod.slowmode.disabled", lang))).queue()
            } else {
                event.replyEmbeds(EmbedUtils.successEmbed(LocaleManager.t("mod.slowmode.success", lang, "duration" to "$seconds"))).queue()
            }
        }
    }
}
