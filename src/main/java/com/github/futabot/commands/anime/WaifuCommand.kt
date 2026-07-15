package com.github.futabot.commands.anime

import com.github.futabot.core.Command
import com.github.futabot.core.CommandCategory
import com.github.futabot.database.DatabaseManager
import com.github.futabot.i18n.LocaleManager
import com.github.futabot.utils.EmbedUtils
import okhttp3.OkHttpClient
import okhttp3.Request
import com.google.gson.Gson
import com.google.gson.JsonObject
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import java.util.concurrent.TimeUnit

class WaifuCommand : Command() {
    override val name = "waifu"
    override val description = "Get a random waifu image"
    override val category = CommandCategory.ANIME
    override val aliases = listOf("waifuimg", "randomwaifu")
    override val usage = ""
    override val ownerOnly = false
    override val guildOnly = false

    private val client = OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS).build()
    private val gson = Gson()

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(if (event.isFromGuild) event.guild.id else "en")
        event.channel.sendMessageEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDC9C ${LocaleManager.t("anime.waifu.title", lang)}",
                description = LocaleManager.t("anime.waifu.description", lang),
                color = EmbedUtils.ANIME_COLOR
            ).setImage(getRandomWaifu())
            .build()
        ).queue()
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        event.replyEmbeds(
            EmbedUtils.defaultEmbed(
                title = "\uD83D\uDC9C Random Waifu",
                description = "Here's your random waifu!"
            ).setImage(getRandomWaifu()).build()
        ).queue()
    }

    private fun getRandomWaifu(): String {
        return try {
            val request = Request.Builder()
                .url("https://api.waifu.pics/sfw/waifu")
                .get()
                .build()
            val response = client.newCall(request).execute()
            val body = response.body()?.string() ?: ""
            val json = gson.fromJson(body, JsonObject::class.java)
            json.get("url")?.asString ?: "https://media.tenor.com/images/Anime-Waifu/tenor.gif"
        } catch (e: Exception) {
            "https://media.tenor.com/images/Anime-Waifu/tenor.gif"
        }
    }
}
