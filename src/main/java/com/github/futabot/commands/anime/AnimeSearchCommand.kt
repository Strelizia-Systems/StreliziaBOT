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

class AnimeSearchCommand : Command() {
    override val name = "anime"
    override val description = "Search for an anime on AniList"
    override val category = CommandCategory.ANIME
    override val aliases = listOf("animesearch", "buscaranime")
    override val usage = "<query>"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.STRING, "query", "Anime name to search", true)
    )

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(if (event.isFromGuild) event.guild.id else "en")
        val query = args.trim()

        if (query.isEmpty()) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed(LocaleManager.t("general.invalid_args", lang, "usage" to "f!anime <name>"))
            ).queue()
            return
        }

        event.channel.sendMessageEmbeds(EmbedUtils.defaultEmbed(description = LocaleManager.t("anime.search.title", lang) + "...", color = EmbedUtils.ANIME_COLOR).build()).queue()

        try {
            val result = searchAnime(query)
            if (result != null) {
                event.channel.sendMessageEmbeds(result).queue()
            } else {
                event.channel.sendMessageEmbeds(
                    EmbedUtils.errorEmbed(LocaleManager.t("anime.search.not_found", lang, "query" to query))
                ).queue()
            }
        } catch (e: Exception) {
            event.channel.sendMessageEmbeds(
                EmbedUtils.errorEmbed("Failed to search anime: ${e.message}")
            ).queue()
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val query = event.getOption("query")?.asString ?: return
        event.deferReply().queue()

        try {
            val result = searchAnime(query)
            if (result != null) {
                event.hook.sendMessageEmbeds(result).queue()
            } else {
                event.hook.sendMessageEmbeds(EmbedUtils.errorEmbed("No anime found for **$query**.")).queue()
            }
        } catch (e: Exception) {
            event.hook.sendMessageEmbeds(EmbedUtils.errorEmbed("Error: ${e.message}")).queue()
        }
    }

    private fun searchAnime(query: String): net.dv8tion.jda.api.entities.MessageEmbed? {
        val graphql = """
            {"query":"query{Page(perPage:1){media(search:\"$query\",type:ANIME){title{romaji english native}description averageScore genres episodes status season seasonYear coverImage{large}id}}}"}
        """.trimIndent()

        val request = Request.Builder()
            .url("https://graphql.anilist.co")
            .post(okhttp3.RequestBody.create(
                okhttp3.MediaType.parse("application/json"),
                graphql
            ))
            .build()

        val response = client.newCall(request).execute()
        val body = response.body()?.string() ?: return null
        val json = gson.fromJson(body, JsonObject::class.java)
        val media = json.getAsJsonObject("data")?.getAsJsonObject("Page")
            ?.getAsJsonArray("media")?.firstOrNull()?.asJsonObject ?: return null

        val title = media.getAsJsonObject("title")
        val romaji = title.get("romaji")?.asString ?: "Unknown"
        val english = title.get("english")?.asString ?: ""
        val native = title.get("native")?.asString ?: ""
        val description = media.get("description")?.asString?.take(300) ?: "No description"
        val score = media.get("averageScore")?.asString ?: "?"
        val episodes = media.get("episodes")?.asString ?: "?"
        val status = media.get("status")?.asString ?: "?"
        val season = media.get("season")?.asString ?: "?"
        val seasonYear = media.get("seasonYear")?.asString ?: ""
        val coverImage = media.getAsJsonObject("coverImage")?.get("large")?.asString ?: ""
        val genres = media.getAsJsonArray("genres")?.map { it.asString }?.joinToString(", ") ?: ""

        return EmbedUtils.defaultEmbed(
            title = "\uD83C\uDFF4 $romaji",
            description = buildString {
                if (english.isNotEmpty() && english != romaji) append("**English:** $english\n")
                if (native.isNotEmpty()) append("**Native:** $native\n")
                append("\n${description.replace("<br>", "").replace("\\n", "\n")}")
            },
            color = EmbedUtils.ANIME_COLOR
        )
            .addField("Score", "$score%", true)
            .addField("Episodes", episodes, true)
            .addField("Status", status, true)
            .addField("Season", "$season $seasonYear", true)
            .addField("Genres", genres, false)
            .setThumbnail(coverImage)
            .setFooter("Powered by AniList")
            .build()
    }
}
