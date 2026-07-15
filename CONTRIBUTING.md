# Contributing to FutabaBOT

Thank you for your interest in contributing to FutabaBOT!

## How to Contribute

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## Development Setup

1. Clone the repo
2. Make sure you have Java 17+ installed
3. Configure `config.yml` with your bot token
4. Run `./gradlew run` to test

## Code Style

- Follow Kotlin coding conventions
- Use descriptive variable/function names
- Add documentation comments for public APIs
- Keep functions focused and short

## Pull Request Guidelines

- Describe what your PR does
- Reference any related issues
- Make sure the bot builds and runs
- Test your changes before submitting

## Reporting Issues

- Use the GitHub Issues page
- Include steps to reproduce
- Include your Java/Kotlin version
- Include bot version (from build.gradle.kts)

## Adding New Commands

1. Create a new class in the appropriate `commands/` subdirectory
2. Extend the `Command` abstract class
3. Implement `execute()` and optionally `executeSlash()`
4. Register the command in `CommandHandler.registerAll()`
5. Add translations to all language files

## License

By contributing, you agree that your contributions will be licensed under the MIT License.
