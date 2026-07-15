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

class UnmuteCommand : Command() {
    override val name = "unmute"
    override val description = "Unmute a user in the server"
    override val category = CommandCategory.MODERATION
    override val aliases = listOf("desmutar", "desilenciar")
    override val usage = "<@user>"
    override val ownerOnly = false
    override val guildOnly = true
    override val permissions = listOf("MODERATE_MEMBERS")
    override val options = listOf(
        OptionData(OptionType.USER, "user", "The user to unmute", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(event.guild.id)
        val mentions = event.message.mentions.members

        if (mentions.isEmpty()) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.invalid_args", lang, "usage" to getFullUsage(event.guild.selfMember.user.name.lowercase() + "!")))
            ).queue()
            return
        }

        val target = mentions.first()
        target.timeout(false).queue {
            event.channel.sendMessageEmbeds(
                EmbedUtils.moderationEmbed(
                    LocaleManager.t("mod.unmute.title", lang),
                    LocaleManager.t("mod.unmute.success", lang, "user" to target.user.asName)
                )
                    .setThumbnail(target.user.effectiveAvatarUrl)
                    .build()
            ).queue()
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val lang = DatabaseManager.getGuildLanguage(event.guild?.id ?: "en")
        val target = event.getOption("user")?.asMember ?: return

        target.timeout(false).queue {
            event.replyEmbeds(
                EmbedUtils.moderationEmbed(
                    LocaleManager.t("mod.unmute.title", lang),
                    LocaleManager.t("mod.unmute.success", lang, "user" to target.user.asName)
                ).build()
            ).queue()
        }
    }
}
