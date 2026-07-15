package com.github.futabot.listeners

import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter

class MemberLeaveListener : ListenerAdapter() {

    override fun onGuildMemberRemove(event: GuildMemberRemoveEvent) {
        val guild = event.guild
        val user = event.user

        val systemChannel = guild.systemChannel ?: return

        systemChannel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDC94 Goodbye!",
                description = "**${user.asName}** has left **${guild.name}**.\nWe now have **${guild.memberCount}** members.",
                color = EmbedUtils.ERROR_COLOR
            ).setThumbnail(user.effectiveAvatarUrl)
                .build()
        ).queue()
    }
}
