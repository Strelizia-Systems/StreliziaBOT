package com.github.futabot

import com.github.futabot.core.FutabaBot

lateinit var futabaBot: FutabaBot
    private set

fun main() {
    Runtime.getRuntime().addShutdownHook(Thread {
        if (::futabaBot.isInitialized) {
            futabaBot.shutdown()
        }
    })

    futabaBot = FutabaBot()
    futabaBot.start()
}
