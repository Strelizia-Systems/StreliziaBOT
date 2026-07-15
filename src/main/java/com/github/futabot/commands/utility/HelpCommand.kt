package com.github.futabot.commands.utility

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.futabaBot
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.TimeUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent

class HelpCommand(private val config: com.github.futabot.config.BotConfig) : Command() {
    override val name = "help"
    override val description = "Show all available commands"
    override val category = CommandCategory.BOT_INFO
    override val aliases = listOf("ajuda", "comandos", "commands")
    override val usage = "[command]"
    override val ownerOnly = false
    override val guildOnly = false

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val prefix = if (event.isFromGuild) {
            com.github.futabot.database.DatabaseManager.getGuildPrefix(event.guild.id)
        } else config.prefix

        if (args.isNotEmpty()) {
            val cmd = futabaBot.commandHandler.getCommand(args.trim().lowercase())
            if (cmd != null) {
                event.channel.sendMessageEmbeds(
                    EmbedUtils.defaultEmbed(
                        title = "\u2139\uFE0F Command: ${cmd.name}",
                        description = buildString {
                            append("**Description:** ${cmd.description}\n")
                            append("**Category:** ${cmd.category.emoji} ${cmd.category.displayName}\n")
                            append("**Usage:** `${cmd.getFullUsage(prefix)}`\n")
                            if (cmd.aliases.isNotEmpty()) append("**Aliases:** ${cmd.aliases.joinToString(", ")}\n")
                            if (cmd.permissions.isNotEmpty()) append("**Permissions:** ${cmd.permissions.joinToString(", ")}\n")
                            if (cmd.ownerOnly) append("**Owner Only:** Yes\n")
                            if (cmd.guildOnly) append("**Server Only:** Yes\n")
                        },
                        color = EmbedUtils.FUTABA_COLOR
                    ).build()
                ).queue()
            } else {
                event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Command not found: `$args`")).queue()
            }
            return
        }

        val commands = futabaBot.commandHandler.getAllCommands().filter { !it.ownerOnly }
        val embed = EmbedUtils.defaultEmbed(
            title = "\uD83C\uDFF3 FutabaBOT Help",
            description = "Use `${prefix}help <command>` for more info on a command.\nOr use `/command` to use slash commands!",
            color = EmbedUtils.FUTABA_COLOR
        )

        val categories = com.github.futabot.core.CommandCategory.values()
        for (cat in categories) {
            if (cat == com.github.futabot.core.CommandCategory.OWNER) continue
            val catCommands = commands.filter { it.category == cat }
            if (catCommands.isNotEmpty()) {
                embed.addField(
                    "${cat.emoji} ${cat.displayName}",
                    catCommands.joinToString(", ") { "`${it.name}`" },
                    false
                )
            }
        }

        embed.setFooter("Total commands: ${commands.size} | Prefix: $prefix")
        event.channel.sendMessageEmbeds(embed.build()).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val commands = futabaBot.commandHandler.getAllCommands().filter { !it.ownerOnly }
        val embed = EmbedUtils.defaultEmbed(
            title = "\uD83C\uDFF3 FutabaBOT Help",
            description = "All available commands:",
            color = EmbedUtils.FUTABA_COLOR
        )

        val categories = com.github.futabot.core.CommandCategory.values()
        for (cat in categories) {
            if (cat == com.github.futabot.core.CommandCategory.OWNER) continue
            val catCommands = commands.filter { it.category == cat }
            if (catCommands.isNotEmpty()) {
                embed.addField(
                    "${cat.emoji} ${cat.displayName}",
                    catCommands.joinToString(", ") { "`${it.name}`" },
                    false
                )
            }
        }

        event.replyEmbeds(embed.build()).setEphemeral(true).queue()
    }
}
