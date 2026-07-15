package com.github.futabot.core

import com.github.futabot.commands.*
import com.github.futabot.commands.anime.*
import com.github.futabot.commands.fun.*
import com.github.futabot.commands.giveaway.*
import com.github.futabot.commands.moderation.*
import com.github.futabot.commands.owner.*
import com.github.futabot.commands.social.*
import com.github.futabot.commands.utility.*
import com.github.futabot.config.BotConfig
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent

class CommandHandler(private val config: BotConfig) {
    private val commands = mutableMapOf<String, Command>()
    private val cooldowns = mutableMapOf<String, Long>()

    fun registerAll() {
        // Moderation
        register(BanCommand())
        register(UnbanCommand())
        register(KickCommand())
        register(MuteCommand())
        register(UnmuteCommand())
        register(WarnCommand())
        register(WarningsCommand())
        register(PurgeCommand())
        register(SlowmodeCommand())

        // Fun & Social
        register(EightBallCommand())
        register(ShipCommand())
        register(RateCommand())
        register(RoleplayCommand())
        register(SmugCommand())
        register(BlushCommand())
        register(CryCommand())
        register(CoinFlipCommand())
        register(RollCommand())
        register(QuoteCommand())
        register(Magic8BallCommand())

        // Anime
        register(AnimeSearchCommand())
        register(WaifuCommand())
        register(MangaSearchCommand())
        register(AnimeQuoteCommand())
        register(AnimeCharacterCommand())

        // Utility
        register(PingCommand())
        register(ServerInfoCommand())
        register(UserInfoCommand())
        register(AvatarCommand())
        register(RoleInfoCommand())
        register(InviteCommand())
        register(HelpCommand(config))
        register(UptimeCommand())

        // Social
        register(ProfileCommand())
        register(LeaderboardCommand())
        register(ReputationCommand())
        register(CoinsCommand())

        // Giveaway
        register(GiveawayCommand())
        register(GiveawayEndCommand())
        register(GiveawayRerollCommand())

        // Owner
        register(ShutdownCommand())
        register(EvalCommand())
        register(ReloadCommand())
        register(SayCommand())
        register(DMCommand())
        register(BlacklistCommand())
        register(StatsCommand())

        println("[Commands] Registered ${commands.size} commands.")
    }

    private fun register(command: Command) {
        commands[command.name.lowercase()] = command
        command.aliases.forEach { commands[it.lowercase()] = command }
    }

    fun getCommand(name: String): Command? = commands[name.lowercase()]

    fun getAllCommands(): List<Command> = commands.values.distinctBy { it.name }

    fun getCommandsByCategory(category: CommandCategory): List<Command> {
        return commands.values.filter { it.category == category }.distinctBy { it.name }
    }

    suspend fun handleCommand(event: MessageReceivedEvent) {
        val message = event.message.contentRaw
        val guild = event.guild
        val prefix = DatabaseManager.getGuildPrefix(guild.id)
        val lang = DatabaseManager.getGuildLanguage(guild.id)

        // Check if message starts with prefix
        if (!message.lowercase().startsWith(prefix.lowercase())) return

        val args = message.removePrefix(prefix).trim().split("\\s+".toRegex())
        if (args.isEmpty()) return

        val commandName = args[0].lowercase()
        val command = getCommand(commandName) ?: return
        val commandArgs = if (args.size > 1) args.subList(1, args.size).joinToString(" ") else ""

        // Check blacklist
        if (DatabaseManager.isBlacklisted(event.author.id) && !command.ownerOnly) {
            return
        }

        // Owner check
        if (command.ownerOnly && event.author.id != config.ownerId) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.owner_only", lang))
            ).queue()
            return
        }

        // Guild only check
        if (command.guildOnly && event.isFromGuild.not()) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.not_guild", lang))
            ).queue()
            return
        }

        // Permission check
        if (command.permissions.isNotEmpty()) {
            val member = event.member ?: return
            val missingPerms = command.permissions.filter { !member.hasPermission(net.dv8tion.jda.api.Permission.valueOf(it)) }
            if (missingPerms.isNotEmpty()) {
                event.channel.sendMessageEmbeds(
                    EmbedUtils.errorEmbed(LocaleManager.t("general.no_permission", lang))
                ).queue()
                return
            }
        }

        // Cooldown check (owner bypasses cooldown)
        if (event.author.id != config.ownerId) {
            val cooldownKey = "${event.author.id}:${command.name}"
            val now = System.currentTimeMillis()
            val lastUsed = cooldowns[cooldownKey] ?: 0L
            val cooldownMs = 3000L // 3 second cooldown
            if (now - lastUsed < cooldownMs) {
                val remaining = ((cooldownMs - (now - lastUsed)) / 1000.0).toInt().coerceAtLeast(1)
                event.channel.sendMessageEmbeds(
                    EmbedUtils.warningEmbed(LocaleManager.t("general.cooldown", lang, "time" to "$remaining"))
                ).queue()
                return
            }
            cooldowns[cooldownKey] = now
        }

        // Execute
        try {
            command.execute(event, commandArgs)
        } catch (e: Exception) {
            println("[Commands] Error executing ${command.name}: ${e.message}")
            e.printStackTrace()
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.error", lang, "error" to (e.message ?: "Unknown error")))
            ).queue()
        }
    }

    suspend fun handleSlashCommand(event: SlashCommandInteractionEvent) {
        val commandName = event.name
        val command = commands[commandName.lowercase()] ?: return
        val lang = if (event.isFromGuild) DatabaseManager.getGuildLanguage(event.guild!!.id) else "en"

        if (command.ownerOnly && event.user.id != config.ownerId) {
            event.replyEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("general.owner_only", lang))).setEphemeral(true).queue()
            return
        }

        try {
            command.executeSlash(event)
        } catch (e: Exception) {
            event.replyEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("general.error", lang, "error" to (e.message ?: "Unknown error"))))
                .setEphemeral(true).queue()
        }
    }
}
