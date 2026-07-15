package com.github.futabot.listeners

import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter

class MemberJoinListener : ListenerAdapter() {

    override fun onGuildMemberJoin(event: GuildMemberJoinEvent) {
        val guild = event.guild
        val member = event.member
        val user = member.user

        // Send welcome message
        val welcomeChannelId = guild.systemChannel?.id ?: return

        guild.getTextChannelById(welcomeChannelId)?.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDF38 Welcome!",
                description = "Welcome **${user.asName}** to **${guild.name}**!\nWe now have **${guild.memberCount}** members!",
                color = EmbedUtils.SUCCESS_COLOR
            ).setThumbnail(user.effectiveAvatarUrl)
                .build()
        )?.queue()
    }
}
