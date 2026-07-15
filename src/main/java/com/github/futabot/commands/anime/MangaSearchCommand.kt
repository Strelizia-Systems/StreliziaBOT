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
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.OptionData
import java.util.concurrent.TimeUnit

class MangaSearchCommand : Command() {
    override val name = "manga"
    override val description = "Search for a manga on AniList"
    override val category = CommandCategory.ANIME
    override val aliases = listOf("mangasearch", "buscarmanga")
    override val usage = "<query>"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.STRING, "query", "Manga name to search", true)
    )

    private val client = OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS).build()
    private val gson = Gson()

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(if (event.isFromGuild) event.guild.id else "en")
        val query = args.trim()

        if (query.isEmpty()) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("general.invalid_args", lang, "usage" to "f!manga <name>"))).queue()
            return
        }

        try {
            val result = searchManga(query)
            if (result != null) {
                event.channel.sendMessageEmbeds(result).queue()
            } else {
                event.channel.sendMessageEmbeds(
                    EmbedUtils.errorEmbed(LocaleManager.t("anime.manga.not_found", lang, "query" to query))
                ).queue()
            }
        } catch (e: Exception) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Failed to search manga: ${e.message}")).queue()
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val query = event.getOption("query")?.asString ?: return
        event.deferReply().queue()

        try {
            val result = searchManga(query)
            if (result != null) {
                event.hook.sendMessageEmbeds(result).queue()
            } else {
                event.hook.sendMessageEmbeds(EmbedUtils.errorEmbed("No manga found for **$query**.")).queue()
            }
        } catch (e: Exception) {
            event.hook.sendMessageEmbeds(EmbedUtils.errorEmbed("Error: ${e.message}")).queue()
        }
    }

    private fun searchManga(query: String): net.dv8tion.jda.api.entities.MessageEmbed? {
        val graphql = """
            {"query":"query{Page(perPage:1){media(search:\"$query\",type:MANGA){title{romaji english native}description averageScore genres chapters status coverImage{large}}}}"}
        """.trimIndent()

        val request = Request.Builder()
            .url("https://graphql.anilist.co")
            .post(okhttp3.RequestBody.create(okhttp3.MediaType.parse("application/json"), graphql))
            .build()

        val response = client.newCall(request).execute()
        val body = response.body()?.string() ?: return null
        val json = gson.fromJson(body, JsonObject::class.java)
        val media = json.getAsJsonObject("data")?.getAsJsonObject("Page")
            ?.getAsJsonArray("media")?.firstOrNull()?.asJsonObject ?: return null

        val title = media.getAsJsonObject("title")
        val romaji = title.get("romaji")?.asString ?: "Unknown"
        val english = title.get("english")?.asString ?: ""
        val description = media.get("description")?.asString?.take(300) ?: "No description"
        val score = media.get("averageScore")?.asString ?: "?"
        val chapters = media.get("chapters")?.asString ?: "?"
        val status = media.get("status")?.asString ?: "?"
        val coverImage = media.getAsJsonObject("coverImage")?.get("large")?.asString ?: ""
        val genres = media.getAsJsonArray("genres")?.map { it.asString }?.joinToString(", ") ?: ""

        return EmbedUtils.defaultEmbed(
            title = "\uD83D\uDCD6 $romaji",
            description = if (english.isNotEmpty() && english != romaji) "**English:** $english\n\n${description.replace("<br>", "").replace("\\n", "\n")}" else description.replace("<br>", "").replace("\\n", "\n"),
            color = EmbedUtils.ANIME_COLOR
        )
            .addField("Score", "$score%", true)
            .addField("Chapters", chapters, true)
            .addField("Status", status, true)
            .addField("Genres", genres, false)
            .setThumbnail(coverImage)
            .setFooter("Powered by AniList")
            .build()
    }
}
