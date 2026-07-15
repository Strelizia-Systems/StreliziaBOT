package com.github.futabot.commands.utility

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class RoleInfoCommand : Command() {
    override val name = "roleinfo"
    override val description = "Get information about a role"
    override val category = CommandCategory.UTILITY
    override val aliases = listOf("cargo")
    override val usage = "<@role>"
    override val ownerOnly = false
    override val guildOnly = true
    override val options = listOf(
        OptionData(OptionType.ROLE, "role", "The role to get info about", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val role = event.message.mentions.roles.firstOrNull()
        if (role == null) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Please mention a role!")).queue()
            return
        }

        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDFF3 Role Info - ${role.name}",
                color = role.color ?: EmbedUtils.INFO_COLOR
            )
                .addField("ID", role.id, true)
                .addField("Color", if (role.color != null) "#${Integer.toHexString(role.color!!.rgb).substring(2)}" else "None", true)
                .addField("Mentionable", if (role.isMentionable) "Yes" else "No", true)
                .addField("Hoisted", if (role.isHoisted) "Yes" else "No", true)
                .addField("Members", "${role.members.size}", true)
                .addField("Position", "${role.position}", true)
                .build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val role = event.getOption("role")?.asRole ?: return
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDFF3 Role Info - ${role.name}",
                color = role.color ?: EmbedUtils.INFO_COLOR
            )
                .addField("ID", role.id, true)
                .addField("Members", "${role.members.size}", true)
                .addField("Mentionable", if (role.isMentionable) "Yes" else "No", true)
                .build()
        ).queue()
    }
}
