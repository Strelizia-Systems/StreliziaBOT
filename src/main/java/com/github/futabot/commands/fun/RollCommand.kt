package com.github.futabot.commands.`fun`

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.utils.EmbedUtils
import com.github.futabot.utils.RandomUtils
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData

class RollCommand : Command() {
    override val name = "roll"
    override val description = "Roll a dice"
    override val category = CommandCategory.FUN
    override val aliases = listOf("dado", "dice")
    override val usage = "[sides]"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.INTEGER, "sides", "Number of sides (default 6)")
    )

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val sides = args.trim().toIntOrNull() ?: 6
        val result = RandomUtils.roll(sides)
        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDFB2 Roll",
                description = "You rolled a **$result** (1-$sides)!",
                color = EmbedUtils.ANIME_COLOR
            ).build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val sides = event.getOption("sides")?.asLong?.toInt() ?: 6
        val result = RandomUtils.roll(sides)
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83C\uDFB2 Roll",
                description = "You rolled a **$result** (1-$sides)!"
            ).build()
        ).queue()
    }
}
