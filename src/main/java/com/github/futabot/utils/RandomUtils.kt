package com.github.futabot.utils

import kotlin.random.Random

object RandomUtils {

    fun <T> randomFrom(list: List<T>): T? = if (list.isEmpty()) null else list[Random.nextInt(list.size)]

    fun <T> randomFrom(vararg items: T): T = items[Random.nextInt(items.size)]

    fun percentage(): Int = Random.nextInt(101)

    fun roll(dice: Int = 100): Int = Random.nextInt(1, dice + 1)

    fun coinFlip(): Boolean = Random.nextBoolean()

    fun randomColor(): java.awt.Color = java.awt.Color(Random.nextInt(256), Random.nextInt(256), Random.nextInt(256))

    fun randomHexColor(): String = "#${String.format("%06X", Random.nextInt(0xFFFFFF + 1))}"

    val eightBallAnswers = listOf(
        "It is certain.", "It is decidedly so.", "Without a doubt.",
        "Yes, definitely.", "You may rely on it.", "As I see it, yes.",
        "Most likely.", "Outlook good.", "Yes.",
        "Signs point to yes.", "Reply hazy, try again.",
        "Ask again later.", "Better not tell you now.",
        "Cannot predict now.", "Concentrate and ask again.",
        "Don't count on it.", "My reply is no.",
        "My sources say no.", "Outlook not so good.",
        "Very doubtful."
    )

    val roleplayActions = mapOf(
        "hug" to Triple(
            listOf("\uD83E\uDD17", "\uD83E\uDD1C", "\uD83D\uDC9A", "\uD83D\uDC9B"),
            listOf("hugs", "gives a warm hug to", "embraces", "cuddles up to"),
            listOf("hugged", "gave a warm hug to", "embraced", "cuddled up to")
        ),
        "kiss" to Triple(
            listOf("\uD83D\uDC8C", "\uD83D\uDC95", "\uD83D\uDC97", "\uD83D\uDC98", "\u2764\uFE0F"),
            listOf("kisses", "gives a kiss to", "plants a kiss on"),
            listOf("kissed", "gave a kiss to", "planted a kiss on")
        ),
        "slap" to Triple(
            listOf("\uD83D\uDC4B", "\uD83D\uDE44", "\uD83D\uDE16"),
            listOf("slaps", "gives a slap to", "facepalms"),
            listOf("slapped", "gave a slap to", "facepalmed")
        ),
        "poke" to Triple(
            listOf("\uD83D\uDC49", "\uD83E\uDD1F", "\uD83D\uDC47"),
            listOf("pokes", "prods", "boops"),
            listOf("poked", "prodded", "booped")
        ),
        "pat" to Triple(
            listOf("\uD83E\uDD70", "\uD83E\uDD7A", "\u2728"),
            listOf("pats", "gently pats", "pets"),
            listOf("patted", "gently patted", "petted")
        ),
        "highfive" to Triple(
            listOf("\u270B", "\uD83D\uDD90\uFE0F", "\uD83D\uDD96"),
            listOf("high fives", "gives a high five to", "slaps hands with"),
            listOf("high fived", "gave a high five to", "slapped hands with")
        ),
        "cuddle" to Triple(
            listOf("\uD83E\uDD17", "\uD83D\uDE0C", "\uD83E\uDD29"),
            listOf("cuddles", "snuggles up to", "hugs warmly"),
            listOf("cuddled", "snuggled up to", "hugged warmly")
        ),
        "wave" to Triple(
            listOf("\uD83D\uDC4B", "\uD83D\uDC4E", "\u270B"),
            listOf("waves at", "greets", "says hello to"),
            listOf("waved at", "greeted", "said hello to")
        ),
        "bonk" to Triple(
            listOf("\uD83D\uDD28", "\uD83D\uDC4A", "\u2620\uFE0F"),
            listOf("bonks", "gives a bonk to", "hits"),
            listOf("bonked", "gave a bonk to", "hit")
        ),
        "smug" to Triple(
            listOf("\uD83D\uDE0F", "\uD83E\uDD13", "\uD83D\uDE0E"),
            listOf("is being smug around", "smirks at"),
            listOf("was smug around", "smirked at")
        ),
        "blush" to Triple(
            listOf("\uD83D\uDE33", "\uD83D\uDE1C", "\u2665\uFE0F"),
            listOf("is blushing near", "blushes around"),
            listOf("blushed near", "blushed around")
        ),
        "cry" to Triple(
            listOf("\uD83D\uDE22", "\uD83D\uDE2D", "\uD83E\uDD7A"),
            listOf("cries near", "tears up around"),
            listOf("cried near", "teared up around")
        )
    )

    val waifuImages = listOf(
        "https://media.tenor.com/images/Anime-Waifu/tenor.gif",
        "https://media.tenor.com/images/Anime-Girl/tenor.gif",
        "https://media.tenor.com/images/Manga-Girl/tenor.gif"
    )

    val animeQuotes = listOf(
        "The world isn't perfect. But it's there for us, doing the best it can... and that's what makes it so damn beautiful. - Roy Mustang",
        "I'm not a hero because I want people to call me hero. I'm a hero because I want to be one. - All Might",
        "People's lives don't end when they die. It ends when they lose faith. - Erwin Smith",
        "If you don't take risks, you can't create a future. - Monkey D. Luffy",
        "In order to exceed someone, you need to first recognize your own weakness. - Shikamaru Nara",
        "The only thing we have to fear is fear itself... no, wait, we also have to fear ghosts. - Spike Spiegel",
        "A lesson without pain is meaningless. That's another thing about losing something before you learn to value it. - Edward Elric",
        "I refuse to let fate decide my future. I'll decide it myself. - Naruto Uzumaki",
        "Youth is a lie, but it's only a lie while it lasts. - Shirou Emiya",
        "The true sword is not made of steel, nor any material on this world. - Vergil",
        "If nobody cares, then you can do what you want. - Saitama",
        "The moment you give up is the moment you let someone else win. - Kobe Bryant (anime moment)",
        "I'll take a potato chip... and eat it! - Light Yagami",
        "Believe it! - Naruto Uzumaki",
        "I am the bone of my sword. Unlimited Blade Works. - Shirou Emiya",
        "The only thing that can defeat me is me. - Gojo Satoru",
        "It's not about whether or not you can win, it's about whether or not you'll fight. - Guts",
        "You should enjoy the little detours to the fullest. Because that's where you'll find the things more important than what you want. - Ging Freecss",
        "Hard work is useless without talent, but talent is useless without hard work. - Koro-sensei",
        "I will become the Pirate King! - Monkey D. Luffy"
    )
}
