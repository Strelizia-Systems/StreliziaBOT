package com.github.futabot.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory
import java.io.File

data class BotConfig(
    val token: String = "",
    val ownerId: String = "",
    val prefix: String = "f!",
    val status: StatusConfig = StatusConfig(),
    val logging: LoggingConfig = LoggingConfig(),
    val welcome: MessageConfig = MessageConfig(),
    val goodbye: MessageConfig = MessageConfig(),
    val leveling: LevelingConfig = LevelingConfig(),
    val giveaway: GiveawayConfig = GiveawayConfig(),
    val moderation: ModerationConfig = ModerationConfig(),
    val language: String = "en"
) {
    data class StatusConfig(
        val type: String = "WATCHING",
        val text: String = "f!help | Anime & Fun",
        val streamUrl: String = ""
    )

    data class LoggingConfig(
        val enabled: Boolean = true,
        val logChannelId: String = ""
    )

    data class MessageConfig(
        val enabled: Boolean = false,
        val channelId: String = "",
        val message: String = ""
    )

    data class LevelingConfig(
        val enabled: Boolean = true,
        val xpPerMessage: Int = 15,
        val cooldownSeconds: Int = 60,
        val levelUpMessage: Boolean = true,
        val roleRewards: Map<Int, String> = emptyMap()
    )

    data class GiveawayConfig(
        val emoji: String = "\uD83C\uDF89",
        val requiredRoleId: String = ""
    )

    data class ModerationConfig(
        val autoMod: AutoModConfig = AutoModConfig()
    )

    data class AutoModConfig(
        val enabled: Boolean = false,
        val maxMentions: Int = 5,
        val maxLinks: Int = 3,
        val spamThreshold: Int = 5
    )

    companion object {
        fun load(): BotConfig {
            val file = File("config.yml")
            if (!file.exists()) {
                throw IllegalStateException(
                    "config.yml not found! Copy config.yml.example to config.yml and fill in your settings."
                )
            }
            val mapper = ObjectMapper(YAMLFactory())
            return mapper.readValue(file, BotConfig::class.java)
        }
    }
}
