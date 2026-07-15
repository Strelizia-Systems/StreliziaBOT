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

class AnimeCharacterCommand : Command() {
    override val name = "character"
    override val description = "Search for an anime character"
    override val category = CommandCategory.ANIME
    override val aliases = listOf("personagem", "char")
    override val usage = "<query>"
    override val ownerOnly = false
    override val guildOnly = false
    override val options = listOf(
        OptionData(OptionType.STRING, "query", "Character name to search", true)
    )

    private val client = OkHttpClient.Builder().connectTimeout(10, TimeUnit.SECONDS).build()
    private val gson = Gson()

    override suspend fun execute(event: MessageReceivedEvent, args: String) {
        val lang = DatabaseManager.getGuildLanguage(if (event.isFromGuild) event.guild.id else "en")
        val query = args.trim()

        if (query.isEmpty()) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed(LocaleManager.t("general.invalid_args", lang, "usage" to "f!character <name>"))).queue()
            return
        }

        try {
            val result = searchCharacter(query)
            if (result != null) {
                event.channel.sendMessageEmbeds(result).queue()
            } else {
                event.channel.sendMessageEmbeds(
                    EmbedUtils.errorEmbed(LocaleManager.t("anime.character.not_found", lang, "query" to query))
                ).queue()
            }
        } catch (e: Exception) {
            event.channel.sendMessageEmbeds(EmbedUtils.errorEmbed("Failed to search character: ${e.message}")).queue()
        }
    }

    override suspend fun executeSlash(event: SlashCommandInteractionEvent) {
        val query = event.getOption("query")?.asString ?: return
        event.deferReply().queue()

        try {
            val result = searchCharacter(query)
            if (result != null) {
                event.hook.sendMessageEmbeds(result).queue()
            } else {
                event.hook.sendMessageEmbeds(EmbedUtils.errorEmbed("No character found for **$query**.")).queue()
            }
        } catch (e: Exception) {
            event.hook.sendMessageEmbeds(EmbedUtils.errorEmbed("Error: ${e.message}")).queue()
        }
    }

    private fun searchCharacter(query: String): net.dv8tion.jda.api.entities.MessageEmbed? {
        val graphql = """
            {"query":"query{Page(perPage:1){characters(search:\"$query\"){name{full native alternative}description image{large}favourites media(perPage:3){title{romaji}}}}}"}
        """.trimIndent()

        val request = Request.Builder()
            .url("https://graphql.anilist.co")
            .post(okhttp3.RequestBody.create(okhttp3.MediaType.parse("application/json"), graphql))
            .build()

        val response = client.newCall(request).execute()
        val body = response.body()?.string() ?: return null
        val json = gson.fromJson(body, JsonObject::class.java)
        val character = json.getAsJsonObject("data")?.getAsJsonObject("Page")
            ?.getAsJsonArray("characters")?.firstOrNull()?.asJsonObject ?: return null

        val name = character.getAsJsonObject("name")
        val fullName = name.get("full")?.asString ?: "Unknown"
        val native = name.get("native")?.asString ?: ""
        val description = character.get("description")?.asString?.take(300) ?: "No description"
        val image = character.getAsJsonObject("image")?.get("large")?.asString ?: ""
        val favourites = character.get("favourites")?.asInt ?: 0

        return EmbedUtils.defaultEmbed(
            title = "\uD83D\uDC64 $fullName",
            description = buildString {
                if (native.isNotEmpty()) append("**Japanese:** $native\n\n")
                append(description.replace("<br>", "").replace("\\n", "\n"))
            },
            color = EmbedUtils.ANIME_COLOR
        )
            .addField("Favorites", "$favourites \u2764", true)
            .setThumbnail(image)
            .setFooter("Powered by AniList")
            .build()
    }
}
