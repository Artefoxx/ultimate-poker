# Ultimate Poker

[![Scala CI](https://github.com/Artefoxx/ultimate-poker/actions/workflows/build.yml/badge.svg)](https://github.com/Artefoxx/ultimate-poker/actions/workflows/build.yml)
[![Coverage Status](https://coveralls.io/repos/github/Artefoxx/ultimate-poker/badge.svg?branch=main)](https://coveralls.io/github/Artefoxx/ultimate-poker?branch=main)

A university software engineering project implementing **Ultimate Texas Hold'em** in Scala 3, focusing on modular architecture, design patterns and automated testing.

## Project overview

Ultimate Poker allows players to play against a dealer using both a graphical user interface (GUI) and a text-based user interface (TUI).

Both interfaces are synchronized through the Observer Pattern and share the same game controller.

## Implemented features

- Standard 52-card deck and deck shuffling
- Complete game flow: PreFlop, Flop, River and Showdown
- Ante, Blind and Play bets
- Automatic poker hand evaluation
- Winner determination and automatic payouts
- Multiple rounds with persistent player balance
- Undo and Redo functionality
- Graphical User Interface using Scala Swing
- Event-based Text User Interface
- Synchronized GUI and TUI
- Dynamic button validation based on game state
- Error handling using Option and Try
- Comprehensive automated tests

## Architecture

The project follows the **Model-View-Controller (MVC)** architecture and uses several design patterns:

- Observer
- Command
- State
- Chain of Responsibility
- Strategy
- Factory Method


## Tech Stack

- Scala 3.9.0
- Java 21
- sbt
- Scala Swing
- ScalaTest
- Scoverage & Stryker4s

## Getting Started

Requirements: JDK 21 and sbt.

```bash
git clone https://github.com/Artefoxx/ultimate-poker.git
cd ultimate-poker
sbt run
```

## Contributors

A collaborative university project developed by two students. Contributions and responsibilities are documented through the Git commit history.

## License

MIT — see [LICENSE](LICENSE).