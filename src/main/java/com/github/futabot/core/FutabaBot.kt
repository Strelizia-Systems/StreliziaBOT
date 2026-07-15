package com.github.futabot.core

import com.github.futabot.config.BotConfig
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.listeners.*
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.TimeUtils
import net.dv8tion.jda.api.OnlineStatus
import net.dv8tion.jda.api.entities.Activity
import net.dv8tion.jda.api.JDABuilder
import net.dv8tion.jda.api.requests.GatewayIntent
import net.dv8tion.jda.api.utils.ChunkingPolicy
import net.dv8tion.jda.api.utils.MemberCachePolicy
import javax.security.auth.login.LoginException

class FutabaBot {
    lateinit var jda: net.dv8tion.jda.api.JDA
        private set
    lateinit var config: BotConfig
        private set
    lateinit var commandHandler: CommandHandler
        private set

    private var startTime: Long = System.currentTimeMillis()

    fun start() {
        println("╔══════════════════════════════════════╗")
        println("║         FutabaBOT v1.0.0            ║")
        println("║   Anime & Social Discord Bot         ║")
        println("╚══════════════════════════════════════╝")

        // Load config
        config = BotConfig.load()
        println("[Config] Configuration loaded.")

        // Initialize database
        DatabaseManager.connect()

        // Load i18n
        LocaleManager.load(config.language)

        // Register commands
        commandHandler = CommandHandler(config)
        commandHandler.registerAll()

        // Build JDA
        val activity = when (config.status.type.uppercase()) {
            "PLAYING" -> Activity.playing(config.status.text)
            "WATCHING" -> Activity.watching(config.status.text)
            "LISTENING" -> Activity.listening(config.status.text)
            "COMPETING" -> Activity.competing(config.status.text)
            "STREAMING" -> {
                if (config.status.streamUrl.isNotEmpty()) {
                    Activity.streaming(config.status.text, config.status.streamUrl)
                } else {
                    Activity.playing(config.status.text)
                }
            }
            else -> Activity.watching(config.status.text)
        }

        try {
            jda = JDABuilder.createDefault(config.token)
                .setActivity(activity)
                .setStatus(OnlineStatus.ONLINE)
                .setChunkingPolicy(ChunkingPolicy.ALL)
                .setMemberCachePolicy(MemberCachePolicy.ALL)
                .enableIntents(
                    GatewayIntent.GUILD_MESSAGES,
                    GatewayIntent.GUILD_MEMBERS,
                    GatewayIntent.GUILD_PRESENCES,
                    GatewayIntent.MESSAGE_CONTENT,
                    GatewayIntent.GUILD_MESSAGE_REACTIONS,
                    GatewayIntent.GUILD_VOICE_STATES,
                    GatewayIntent.DIRECT_MESSAGES
                )
                .addEventListeners(
                    MessageListener(commandHandler),
                    SlashCommandListener(commandHandler),
                    MemberJoinListener(),
                    MemberLeaveListener(),
                    GiveawayListener(),
                    ReactionListener()
                )
                .build()
                .awaitReady()

            startTime = System.currentTimeMillis()

            println("[Bot] Logged in as ${jda.selfUser.name}#${jda.selfUser.discriminator}")
            println("[Bot] Serving ${jda.guilds.size} guilds with ${jda.users.size} users")
            println("[Bot] Registered commands: ${commandHandler.getAllCommands().size}")
            println("[Bot] Default prefix: ${config.prefix}")
            println("[Bot] Owner ID: ${config.ownerId}")
            println("[Bot] Language: ${config.language}")
            println("[Bot] Uptime started at: ${java.time.Instant.now()}")
            println("[Bot] FutabaBOT is ready! 🌸")

        } catch (e: LoginException) {
            println("[Bot] Failed to login: ${e.message}")
            println("[Bot] Make sure your token is correct in config.yml")
            System.exit(1)
        }
    }

    fun getUptime(): String {
        return TimeUtils.formatUptime(System.currentTimeMillis() - startTime)
    }

    fun getStartTime(): Long = startTime

    fun shutdown() {
        println("[Bot] Shutting down FutabaBOT...")
        jda.shutdown()
        DatabaseManager.getConnection()?.close()
        println("[Bot] Goodbye! 🌸")
    }
}
