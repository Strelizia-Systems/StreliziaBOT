package com.github.futabot.utils

import net.dv8tion.jda.api.EmbedBuilder
import net.dv8tion.jda.api.entities.MessageEmbed
import java.awt.Color
import java.time.Instant

object EmbedUtils {
    val FUTABA_COLOR = Color(255, 105, 180) // Hot Pink
    val ERROR_COLOR = Color(220, 20, 60) // Crimson
    val SUCCESS_COLOR = Color(50, 205, 50) // Lime Green
    val WARNING_COLOR = Color(255, 165, 0) // Orange
    val INFO_COLOR = Color(30, 144, 255) // Dodger Blue
    val ANIME_COLOR = Color(218, 112, 214) // Orchid
    val MODERATION_COLOR = Color(128, 0, 128) // Purple
    val GIVEAWAY_COLOR = Color(255, 215, 0) // Gold
    val OWNER_COLOR = Color(139, 69, 19) // Saddle Brown

    fun defaultEmbed(title: String? = null, description: String? = null, color: Color = FUTABA_COLOR): EmbedBuilder {
        return EmbedBuilder().apply {
            if (title != null) setTitle(title)
            if (description != null) setDescription(description)
            setColor(color)
            setFooter("FutabaBOT", "https://i.imgur.com/placeholder.png")
            setTimestamp(Instant.now())
        }
    }

    fun errorEmbed(description: String): MessageEmbed {
        return defaultEmbed(
            title = "\u274C Error",
            description = description,
            color = ERROR_COLOR
        ).build()
    }

    fun successEmbed(description: String): MessageEmbed {
        return defaultEmbed(
            title = "\u2705 Success",
            description = description,
            color = SUCCESS_COLOR
        ).build()
    }

    fun warningEmbed(description: String): MessageEmbed {
        return defaultEmbed(
            title = "\u26A0\uFE0F Warning",
            description = description,
            color = WARNING_COLOR
        ).build()
    }

    fun infoEmbed(title: String, description: String): MessageEmbed {
        return defaultEmbed(
            title = title,
            description = description,
            color = INFO_COLOR
        ).build()
    }

    fun animeEmbed(title: String, description: String): MessageEmbed {
        return defaultEmbed(
            title = title,
            description = description,
            color = ANIME_COLOR
        ).build()
    }

    fun moderationEmbed(title: String, description: String): MessageEmbed {
        return defaultEmbed(
            title = title,
            description = description,
            color = MODERATION_COLOR
        ).build()
    }

    fun giveawayEmbed(prize: String, host: String, endTime: String, emoji: String): MessageEmbed {
        return defaultEmbed(
            title = "\uD83C\uDF89 GIVEAWAY!",
            description = buildString {
                append("**$prize**\n\n")
                append("React with $emoji to enter!\n")
                append("Hosted by: $host\n")
                append("Ends: $endTime")
            },
            color = GIVEAWAY_COLOR
        ).build()
    }

    fun giveawayEndEmbed(prize: String, winners: String): MessageEmbed {
        return defaultEmbed(
            title = "\uD83C\uDF89 GIVEAWAY ENDED",
            description = buildString {
                append("**$prize**\n\n")
                if (winners.isNotEmpty()) {
                    append("Winner(s): $winners")
                } else {
                    append("No valid entries. No winner selected.")
                }
            },
            color = GIVEAWAY_COLOR
        ).build()
    }

    fun ownerEmbed(title: String, description: String): MessageEmbed {
        return defaultEmbed(
            title = "\uD83D\uDD10 $title",
            description = description,
            color = OWNER_COLOR
        ).build()
    }

    fun profileEmbed(
        username: String,
        avatarUrl: String?,
        level: Int,
        xp: Int,
        neededXp: Int,
        reputation: Int,
        coins: Int,
        messageCount: Int
    ): MessageEmbed {
        val xpBar = buildXpBar(xp, neededXp)
        return EmbedBuilder().apply {
            setTitle("\uD83D\uDC64 $username's Profile")
            if (avatarUrl != null) setThumbnail(avatarUrl)
            addField("Level", "$level", true)
            addField("XP", "$xp / $neededXp", true)
            addField("Reputation", "$reputation \u2606", true)
            addField("Coins", "$coins \uD83E\uDE99", true)
            addField("Messages", "$messageCount", true)
            addField("\u200B", "\u200B", true)
            addField("XP Progress", xpBar, false)
            setColor(FUTABA_COLOR)
            setFooter("FutabaBOT | Level $level")
            setTimestamp(Instant.now())
        }.build()
    }

    private fun buildXpBar(current: Int, max: Int): String {
        if (max <= 0) return "\u2588".repeat(10)
        val progress = (current.toDouble() / max * 10).toInt().coerceIn(0, 10)
        return "`" + "\u2588".repeat(progress) + "\u2591".repeat(10 - progress) + "`"
    }
}
