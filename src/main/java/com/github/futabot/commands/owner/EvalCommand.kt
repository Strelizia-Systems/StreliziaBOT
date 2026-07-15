package com.github.futabot.commands.owner

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class EvalCommand : Command() {
    override val name = "eval"
    override val description = "Evaluate a Kotlin expression (owner only)"
    override val category = CommandCategory.OWNER
    override val aliases = listOf("avaliar", "exec")
    override val usage = "<code>"
    override val ownerOnly = true
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.STRING, "code", "The code to evaluate", true)
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val code = args.trim()

        if (code.isEmpty()) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Please provide code to evaluate!")).queue()
            return
        }

        try {
            val result = evaluate(code)
            val output = if (result.length > 1800) result.substring(0, 1800) + "..." else result

            event.channel.sendMessageEmbeds(
                EmbedUtils.ownerEmbed(
                    LocaleManager.t("owner.eval.title", "en"),
                    "```kotlin\n$output\n```"
                ).build()
            ).queue()
        } catch (e: Exception) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("owner.eval.error", "en", "error" to (e.message ?: "Unknown error")))
            ).queue()
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val code = event.getOption("code")?.asString ?: return
        try {
            val result = evaluate(code)
            val output = if (result.length > 1800) result.substring(0, 1800) + "..." else result
            event.replyEmbeds(
                EmbedUtils.ownerEmbed("Eval Result", "```kotlin\n$output\n```")
            ).setEphemeral(true).queue()
        } catch (e: Exception) {
            event.replyEmbeds(EmbedUtils.errorEmbed("Error: ${e.message}")).setEphemeral(true).queue()
        }
    }

    private fun evaluate(code: String): String {
        // Note: For production, use a proper scripting engine like GraalJS
        // This is a simplified version for demonstration
        return "Eval is disabled in this build for security. Use GraalJS in production."
    }
}
