package com.github.futabot.database

import java.sql.Connection
import java.sql.DriverManager
import java.util.concurrent.ConcurrentHashMap

object DatabaseManager {
    private var connection: Connection? = null
    private val userCooldowns = ConcurrentHashMap<String, Long>()

    fun connect() {
        try {
            Class.forName("org.sqlite.JDBC")
            connection = DriverManager.getConnection("jdbc:sqlite:futaba.db")
            createTables()
            println("[Database] Connected to SQLite database.")
        } catch (e: Exception) {
            println("[Database] Failed to connect: ${e.message}")
            e.printStackTrace()
        }
    }

    private fun createTables() {
        connection?.createStatement()?.use { stmt ->
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS user_levels (
                    user_id TEXT NOT NULL,
                    guild_id TEXT NOT NULL,
                    xp INTEGER DEFAULT 0,
                    level INTEGER DEFAULT 0,
                    messages INTEGER DEFAULT 0,
                    PRIMARY KEY (user_id, guild_id)
                )
            """)
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS user_coins (
                    user_id TEXT PRIMARY KEY,
                    coins INTEGER DEFAULT 0
                )
            """)
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS user_reputation (
                    user_id TEXT PRIMARY KEY,
                    reputation INTEGER DEFAULT 0
                )
            """)
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS warnings (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id TEXT NOT NULL,
                    guild_id TEXT NOT NULL,
                    moderator_id TEXT NOT NULL,
                    reason TEXT,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """)
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS giveaways (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    message_id TEXT NOT NULL,
                    channel_id TEXT NOT NULL,
                    guild_id TEXT NOT NULL,
                    host_id TEXT NOT NULL,
                    prize TEXT NOT NULL,
                    winner_count INTEGER DEFAULT 1,
                    end_time TIMESTAMP NOT NULL,
                    ended INTEGER DEFAULT 0
                )
            """)
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS blacklist (
                    user_id TEXT PRIMARY KEY,
                    reason TEXT,
                    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                )
            """)
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS guild_settings (
                    guild_id TEXT PRIMARY KEY,
                    prefix TEXT DEFAULT 'f!',
                    language TEXT DEFAULT 'en',
                    welcome_enabled INTEGER DEFAULT 0,
                    welcome_channel TEXT,
                    goodbye_enabled INTEGER DEFAULT 0,
                    goodbye_channel TEXT,
                    log_channel TEXT,
                    leveling_enabled INTEGER DEFAULT 1
                )
            """)
        }
    }

    fun getConnection(): Connection? = connection

    // === XP / Leveling ===
    fun addXp(userId: String, guildId: String, xp: Int): Pair<Int, Boolean> {
        val conn = getConnection() ?: return Pair(0, false)
        val stmt = conn.prepareStatement("""
            INSERT INTO user_levels (user_id, guild_id, xp, level, messages) 
            VALUES (?, ?, ?, 0, 1)
            ON CONFLICT(user_id, guild_id) DO UPDATE SET 
                xp = xp + ?, messages = messages + 1
        """)
        stmt.setString(1, userId)
        stmt.setString(2, guildId)
        stmt.setInt(3, xp)
        stmt.setInt(4, xp)
        stmt.executeUpdate()

        val rs = conn.prepareStatement("SELECT xp, level FROM user_levels WHERE user_id = ? AND guild_id = ?")
            .apply { setString(1, userId); setString(2, guildId) }
            .executeQuery()

        if (rs.next()) {
            val currentXp = rs.getInt("xp")
            val currentLevel = rs.getInt("level")
            val neededXp = getNeededXp(currentLevel + 1)

            if (currentXp >= neededXp) {
                conn.prepareStatement("UPDATE user_levels SET level = level + 1 WHERE user_id = ? AND guild_id = ?")
                    .apply { setString(1, userId); setString(2, guildId) }
                    .executeUpdate()
                return Pair(currentLevel + 1, true)
            }
            return Pair(currentLevel, false)
        }
        return Pair(0, false)
    }

    fun getLevel(userId: String, guildId: String): Triple<Int, Int, Int> {
        val conn = getConnection() ?: return Triple(0, 0, 0)
        val rs = conn.prepareStatement("SELECT xp, level, messages FROM user_levels WHERE user_id = ? AND guild_id = ?")
            .apply { setString(1, userId); setString(2, guildId) }
            .executeQuery()
        return if (rs.next()) {
            Triple(rs.getInt("xp"), rs.getInt("level"), rs.getInt("messages"))
        } else Triple(0, 0, 0)
    }

    fun getLeaderboard(guildId: String, limit: Int = 10): List<Triple<String, Int, Int>> {
        val conn = getConnection() ?: return emptyList()
        val rs = conn.prepareStatement(
            "SELECT user_id, xp, level FROM user_levels WHERE guild_id = ? ORDER BY xp DESC LIMIT ?"
        ).apply { setString(1, guildId); setInt(2, limit) }.executeQuery()

        val results = mutableListOf<Triple<String, Int, Int>>()
        while (rs.next()) {
            results.add(Triple(rs.getString("user_id"), rs.getInt("xp"), rs.getInt("level")))
        }
        return results
    }

    private fun getNeededXp(level: Int): Int = (50 * level * level) + (50 * level)

    // === Coins ===
    fun addCoins(userId: String, amount: Int) {
        val conn = getConnection() ?: return
        conn.prepareStatement("""
            INSERT INTO user_coins (user_id, coins) VALUES (?, ?)
            ON CONFLICT(user_id) DO UPDATE SET coins = coins + ?
        """).apply { setString(1, userId); setInt(2, amount); setInt(3, amount) }
            .executeUpdate()
    }

    fun getCoins(userId: String): Int {
        val conn = getConnection() ?: return 0
        val rs = conn.prepareStatement("SELECT coins FROM user_coins WHERE user_id = ?")
            .apply { setString(1, userId) }.executeQuery()
        return if (rs.next()) rs.getInt("coins") else 0
    }

    // === Reputation ===
    fun addReputation(userId: String, fromId: String): Boolean {
        val conn = getConnection() ?: return false
        val key = "$fromId:$userId"
        val now = System.currentTimeMillis()
        val lastTime = userCooldowns[key] ?: 0L
        if (now - lastTime < 3600000) return false // 1 hour cooldown

        userCooldowns[key] = now
        conn.prepareStatement("""
            INSERT INTO user_reputation (user_id, reputation) VALUES (?, 1)
            ON CONFLICT(user_id) DO UPDATE SET reputation = reputation + 1
        """).apply { setString(1, userId) }.executeUpdate()
        return true
    }

    fun getReputation(userId: String): Int {
        val conn = getConnection() ?: return 0
        val rs = conn.prepareStatement("SELECT reputation FROM user_reputation WHERE user_id = ?")
            .apply { setString(1, userId) }.executeQuery()
        return if (rs.next()) rs.getInt("reputation") else 0
    }

    // === Warnings ===
    fun addWarning(userId: String, guildId: String, moderatorId: String, reason: String) {
        val conn = getConnection() ?: return
        conn.prepareStatement("INSERT INTO warnings (user_id, guild_id, moderator_id, reason) VALUES (?, ?, ?, ?)")
            .apply { setString(1, userId); setString(2, guildId); setString(3, moderatorId); setString(4, reason) }
            .executeUpdate()
    }

    fun getWarnings(userId: String, guildId: String): Int {
        val conn = getConnection() ?: return 0
        val rs = conn.prepareStatement("SELECT COUNT(*) as count FROM warnings WHERE user_id = ? AND guild_id = ?")
            .apply { setString(1, userId); setString(2, guildId) }.executeQuery()
        return if (rs.next()) rs.getInt("count") else 0
    }

    fun getWarningDetails(userId: String, guildId: String): List<Map<String, String>> {
        val conn = getConnection() ?: return emptyList()
        val rs = conn.prepareStatement(
            "SELECT moderator_id, reason, created_at FROM warnings WHERE user_id = ? AND guild_id = ? ORDER BY created_at DESC"
        ).apply { setString(1, userId); setString(2, guildId) }.executeQuery()

        val results = mutableListOf<Map<String, String>>()
        while (rs.next()) {
            results.add(mapOf(
                "moderator" to rs.getString("moderator_id"),
                "reason" to (rs.getString("reason") ?: "No reason"),
                "date" to rs.getString("created_at")
            ))
        }
        return results
    }

    // === Giveaways ===
    fun createGiveaway(messageId: String, channelId: String, guildId: String, hostId: String, prize: String, winnerCount: Int, endTime: Long): Long {
        val conn = getConnection() ?: return -1
        val stmt = conn.prepareStatement(
            "INSERT INTO giveaways (message_id, channel_id, guild_id, host_id, prize, winner_count, end_time) VALUES (?, ?, ?, ?, ?, ?, ?)",
            java.sql.Statement.RETURN_GENERATED_KEYS
        )
        stmt.apply {
            setString(1, messageId)
            setString(2, channelId)
            setString(3, guildId)
            setString(4, hostId)
            setString(5, prize)
            setInt(6, winnerCount)
            setLong(7, endTime)
        }
        stmt.executeUpdate()
        val keys = stmt.generatedKeys
        return if (keys.next()) keys.getLong(1) else -1
    }

    fun endGiveaway(messageId: String) {
        val conn = getConnection() ?: return
        conn.prepareStatement("UPDATE giveaways SET ended = 1 WHERE message_id = ?")
            .apply { setString(1, messageId) }.executeUpdate()
    }

    fun getActiveGiveaways(): List<Map<String, String>> {
        val conn = getConnection() ?: return emptyList()
        val rs = conn.prepareStatement(
            "SELECT message_id, channel_id, guild_id, host_id, prize, winner_count, end_time FROM giveaways WHERE ended = 0"
        ).executeQuery()

        val results = mutableListOf<Map<String, String>>()
        while (rs.next()) {
            results.add(mapOf(
                "message_id" to rs.getString("message_id"),
                "channel_id" to rs.getString("channel_id"),
                "guild_id" to rs.getString("guild_id"),
                "host_id" to rs.getString("host_id"),
                "prize" to rs.getString("prize"),
                "winner_count" to rs.getString("winner_count"),
                "end_time" to rs.getString("end_time")
            ))
        }
        return results
    }

    // === Blacklist ===
    fun blacklistUser(userId: String, reason: String?) {
        val conn = getConnection() ?: return
        conn.prepareStatement("INSERT OR REPLACE INTO blacklist (user_id, reason) VALUES (?, ?)")
            .apply { setString(1, userId); setString(2, reason) }.executeUpdate()
    }

    fun unblacklistUser(userId: String) {
        val conn = getConnection() ?: return
        conn.prepareStatement("DELETE FROM blacklist WHERE user_id = ?")
            .apply { setString(1, userId) }.executeUpdate()
    }

    fun isBlacklisted(userId: String): Boolean {
        val conn = getConnection() ?: return false
        val rs = conn.prepareStatement("SELECT user_id FROM blacklist WHERE user_id = ?")
            .apply { setString(1, userId) }.executeQuery()
        return rs.next()
    }

    // === Guild Settings ===
    fun getGuildPrefix(guildId: String): String {
        val conn = getConnection() ?: return "f!"
        val rs = conn.prepareStatement("SELECT prefix FROM guild_settings WHERE guild_id = ?")
            .apply { setString(1, guildId) }.executeQuery()
        return if (rs.next()) rs.getString("prefix") else "f!"
    }

    fun getGuildLanguage(guildId: String): String {
        val conn = getConnection() ?: return "en"
        val rs = conn.prepareStatement("SELECT language FROM guild_settings WHERE guild_id = ?")
            .apply { setString(1, guildId) }.executeQuery()
        return if (rs.next()) rs.getString("language") else "en"
    }
}
