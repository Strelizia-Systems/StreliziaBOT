# FutabaBOT

<div align="center">

![FutabaBOT](https://img.shields.io/badge/FutabaBOT-v1.0.0-hotpink?style=for-the-badge&labelColor=black)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-7F52FF?style=for-the-badge&labelColor=black)
![JDA](https://img.shields.io/badge/JDA-5.0.0--beta.20-080808?style=for-the-badge&labelColor=black)
![License](https://img.shields.io/badge/License-MIT-green?style=for-the-badge&labelColor=black)
![Discord](https://img.shields.io/badge/Discord-Server-5865F2?style=for-the-badge&labelColor=black&logo=discord&logoColor=white)

**A multipurpose Discord bot with anime, gaming, social, and moderation features.**
Inspired by [Loritta](https://github.com/LorittaBot/Loritta), [Yuno-Gasai](https://github.com/japaneseenrichmentorganization/Yuno-Gasai-2), [AniAvatar](https://github.com/Dendroculus/AniAvatar), and [Laxus](https://github.com/LaxusBot/Laxus).

</div>

---

## Features

### Moderation
- Ban, Kick, Mute, Unmute, Warn
- Warning system with tracking
- Purge/Clear messages
- Slowmode control
- Auto-mod (mention spam, link spam)

### Fun & Social
- Ship (love calculator)
- 8 Ball (magic fortune)
- Rate, Roll, Coinflip
- Roleplay commands (hug, kiss, slap, poke, pat, wave, cuddle, bonk)
- Smug, Blush, Cry reactions
- Random anime quotes

### Anime & Manga
- Search anime on AniList
- Search manga on AniList
- Search anime characters
- Random waifu images
- Random anime quotes

### Social & Profile
- XP/Leveling system with role rewards
- User profile cards
- Server leaderboard
- Reputation system
- Coin economy

### Giveaway System
- Create giveaways with duration, winner count, and prize
- End giveaways early
- Reroll winners
- React to enter

### Utility
- Ping/Latency check
- Server info, User info, Role info
- Avatar lookup
- Help command
- Invite link
- Uptime tracking

### Owner Commands (Bot Owner Only)
- Shutdown
- Eval (disabled by default for security)
- Reload configuration
- Say (send messages to channels)
- DM (send DMs as the bot)
- Blacklist/Unblacklist users
- Bot statistics

### Internationalization
- English (default)
- Portuguese (Brazilian)
- Spanish
- Japanese

---

## Requirements

- **Java 17** or higher
- **Gradle 8.5** (wrapper included)
- A [Discord Bot Token](https://discord.com/developers/applications)
- An [AniList API](https://anilist.co) key (optional, for anime commands)

---

## Quick Start

### 1. Clone the repository

```bash
git clone https://github.com/YOUR_USERNAME/FutabaBOT.git
cd FutabaBOT
```

### 2. Configure the bot

Copy the example config and fill in your values:

```bash
cp src/main/resources/config.yml config.yml
```

Edit `config.yml`:

```yaml
token: "YOUR_BOT_TOKEN_HERE"
owner-id: "YOUR_DISCORD_USER_ID_HERE"
prefix: "f!"
language: "en"
```

### 3. Build and run

```bash
# Build
./gradlew build

# Run
./gradlew run

# Or build a fat JAR
./gradlew shadowJar
java -jar build/libs/FutabaBOT-1.0.0-all.jar
```

---

## Configuration

| Key | Description | Default |
|-----|-------------|---------|
| `token` | Discord bot token | - |
| `owner-id` | Owner's Discord user ID | - |
| `prefix` | Command prefix | `f!` |
| `language` | Default language (`en`, `pt`, `es`, `ja`) | `en` |
| `status.type` | Status type (`PLAYING`, `WATCHING`, `LISTENING`) | `WATCHING` |
| `status.text` | Status text | `f!help \| Anime & Fun` |
| `leveling.enabled` | Enable XP/leveling system | `true` |
| `leveling.xp-per-message` | XP gained per message | `15` |
| `giveaway.emoji` | Giveaway reaction emoji | `🎉` |

---

## Commands

| Command | Category | Description |
|---------|----------|-------------|
| `f!help` | Utility | Show all commands |
| `f!ping` | Utility | Check bot latency |
| `f!serverinfo` | Utility | Server information |
| `f!userinfo [@user]` | Utility | User information |
| `f!avatar [@user]` | Utility | Get user avatar |
| `f!invite` | Utility | Get bot invite link |
| `f!uptime` | Utility | Check bot uptime |
| `f!profile [@user]` | Social | View user profile |
| `f!leaderboard` | Social | Server XP ranking |
| `f!rep @user` | Social | Give reputation point |
| `f!coins` | Social | Check coin balance |
| `f!ban @user [reason]` | Moderation | Ban a user |
| `f!kick @user [reason]` | Moderation | Kick a user |
| `f!mute @user <duration> [reason]` | Moderation | Mute a user |
| `f!unmute @user` | Moderation | Unmute a user |
| `f!warn @user <reason>` | Moderation | Warn a user |
| `f!warnings @user` | Moderation | Check user warnings |
| `f!purge <amount>` | Moderation | Delete messages |
| `f!slowmode <seconds>` | Moderation | Set channel slowmode |
| `f!ship [@user]` | Fun | Love compatibility |
| `f!8ball <question>` | Fun | Magic 8 ball |
| `f!rate [@user]` | Fun | Rate a user |
| `f!roll [sides]` | Fun | Roll a dice |
| `f!coinflip` | Fun | Flip a coin |
| `f!quote` | Fun | Random anime quote |
| `f!hug @user` | Fun | Hug someone |
| `f!kiss @user` | Fun | Kiss someone |
| `f!slap @user` | Fun | Slap someone |
| `f!poke @user` | Fun | Poke someone |
| `f!pat @user` | Fun | Pat someone |
| `f!wave @user` | Fun | Wave at someone |
| `f!bonk @user` | Fun | Bonk someone |
| `f!anime <name>` | Anime | Search anime |
| `f!manga <name>` | Anime | Search manga |
| `f!character <name>` | Anime | Search character |
| `f!waifu` | Anime | Random waifu image |
| `f!animequote` | Anime | Random anime quote |
| `f!giveaway <duration> <winners> <prize>` | Giveaway | Create giveaway |
| `f!giveawayend <message_id>` | Giveaway | End giveaway |
| `f!giveawayreroll <message_id>` | Giveaway | Reroll giveaway |

### Owner Commands

| Command | Description |
|---------|-------------|
| `f!shutdown` | Shut down the bot |
| `f!eval <code>` | Evaluate code |
| `f!reload` | Reload configuration |
| `f!say <channel> <message>` | Send message to channel |
| `f!dm @user <message>` | Send DM as bot |
| `f!blacklist add @user [reason]` | Blacklist a user |
| `f!blacklist remove @user` | Unblacklist a user |
| `f!botstats` | Bot statistics |

---

## Tech Stack

- **Language:** Kotlin
- **Discord API:** JDA 5
- **Build System:** Gradle with Kotlin DSL
- **Database:** SQLite
- **HTTP Client:** OkHttp
- **JSON:** Gson
- **Logging:** Logback + SLF4J
- **i18n:** Custom YAML-based localization

---

## Project Structure

```
FutabaBOT/
├── build.gradle.kts
├── settings.gradle.kts
├── config.yml                    # Your config (gitignored)
├── src/main/java/com/github/futabot/
│   ├── FutabaBOTKt.kt           # Entry point
│   ├── config/
│   │   └── BotConfig.kt         # Configuration loader
│   ├── core/
│   │   ├── FutabaBot.kt         # Bot main class
│   │   ├── Command.kt           # Command base class
│   │   └── CommandHandler.kt    # Command registry & handler
│   ├── commands/
│   │   ├── moderation/          # Ban, kick, mute, warn, etc.
│   │   ├── fun/                 # Ship, 8ball, roleplay, etc.
│   │   ├── anime/               # Anime/manga search, waifu
│   │   ├── utility/             # Ping, info, help, avatar
│   │   ├── social/              # Profile, leaderboard, rep
│   │   ├── giveaway/            # Giveaway system
│   │   └── owner/               # Owner-only commands
│   ├── listeners/               # Event listeners
│   ├── utils/                   # Embeds, time, random utils
│   ├── database/                # SQLite database manager
│   └── i18n/                    # Internationalization
├── src/main/resources/
│   ├── config.yml               # Default config template
│   ├── logback.xml              # Logging configuration
│   └── lang/
│       ├── en.yml               # English translations
│       ├── pt.yml               # Portuguese translations
│       ├── es.yml               # Spanish translations
│       └── ja.yml               # Japanese translations
```

---

## Contributing

Contributions are welcome! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

---

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## Acknowledgments

- [Loritta](https://github.com/LorittaBot/Loritta) - Inspiration for commands and features
- [JDA](https://github.com/DV8FromTheWorld/JDA) - Discord API wrapper
- [AniList](https://anilist.co) - Anime/manga data API
- [waifu.pics](https://waifu.pics) - Waifu images API
