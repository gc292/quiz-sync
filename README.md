# QuizSync

[![Build](https://github.com/gc292/quiz-sync/actions/workflows/build.yml/badge.svg)](https://github.com/gc292/quiz-sync/actions/workflows/build.yml)

A multiplayer quiz game written in Java, originally developed as IsKahoot at
ISCTE. Players join a game by code, answer questions in a Swing client and compete
in teams. A TCP server handles connections and coordinates timed rounds across
multiple games.

The main focus is concurrency: each client has its own handler, games run in a
bounded thread pool, and custom synchronization primitives coordinate answers
and scoring.

![A timed question in the Swing client](docs/images/quiz-round.png)

## Playing a game

The server operator creates a game with a team count, players per team and number
of questions. It starts when all places are filled. Rounds alternate between
individual and team questions, with 15 seconds to answer and a scoreboard update
after each round.

In individual rounds, the first two submitted answers receive a multiplier if
correct. In team rounds, a team gets a bonus when every member answers correctly.
Up to five games run at once; additional full games wait in the executor queue.

## Build and run

Use **JDK 25** and Maven. Run commands from the repository root, since the server
reads the quiz JSON from `src/main/resources/quizzes.json`.

```bash
git clone git@github.com:gc292/quiz-sync.git
cd quiz-sync
mvn clean package
java -cp "target/classes:target/lib/*" server.ServerMain
```

On Windows, replace the classpath separator `:` with `;`:

```powershell
java -cp "target/classes;target/lib/*" server.ServerMain
```

The build copies Gson into `target/lib/`. A classpath containing only
`target/classes` will not load the quiz parser's dependency.

In the server terminal, create a game with two teams, two players per team and
five questions:

```text
new 2 2 5
```

Copy the generated game code. In separate terminals, start four clients, replacing
`ABC123` with that code:

```bash
java -cp "target/classes:target/lib/*" client.ClientMain localhost 2424 ABC123 A Ana
java -cp "target/classes:target/lib/*" client.ClientMain localhost 2424 ABC123 A Bruno
java -cp "target/classes:target/lib/*" client.ClientMain localhost 2424 ABC123 B Carlos
java -cp "target/classes:target/lib/*" client.ClientMain localhost 2424 ABC123 B Diana
```

The client opens a Swing window, so it needs a graphical desktop. The server
listens on TCP port **2424**. Use `list` to inspect games and `quit` to stop it.
Other limits and timings are defined in
[Constants.java](src/main/java/config/Constants.java).

## How the server is organized

```mermaid
flowchart LR
    Clients[Swing clients] -->|TCP object streams| Handlers[Client handlers]
    TUI[Server terminal] --> Server
    Handlers --> Server
    Server --> Pool[Game executor: 5 workers]
    Pool --> Games[GameHandler / GameState]
    Games --> Sync[Round latch and team barriers]
    Games -->|questions and scores| Handlers
```

| Package | Responsibility |
| --- | --- |
| `client` | Connection handling, Swing interface and timer |
| `server` | Login, game lifecycle, answers and score calculation |
| `concurrency` | Custom countdown latch and one-round team barrier |
| `messages` | Serializable requests and responses |
| `model` | Players, teams, questions and quiz data |
| `parser` | JSON loading with Gson |

`ModifiedCountdownLatch` assigns the first-answer multiplier and lets the game
thread wait for all answers or the deadline. `ModifiedBarrier` holds team answer
handlers until the team has answered or the game thread releases them at timeout.
Both use `synchronized`, `wait()` and `notifyAll()`.

[Class diagram](lib/Class_Diagrams/Class_Diagram_19-5-26.png)

## Checks

```bash
mvn clean package
python3 scripts/smoke_test.py
```

GitHub Actions compiles the main code and manual client launchers, then runs a
headless smoke check covering server startup, JSON loading, game creation,
listing and shutdown. It does not exercise Swing or multiplayer timing.

The classes in `src/test/java/` are manual launchers, not assertion-based tests.
They require a running server, a graphical desktop and game codes that match the
current session. See [manual scenarios](docs/testing.md).

## Scope

Games and scores live in memory. Communication uses Java object serialization;
there is no account system, encryption or persistent leaderboard. The fixed pool
limits active games, while its queue and the per-client handler count are not
bounded. This is a coursework implementation for a local or trusted network.

## Author

Guilherme Caria. The original IsKahoot history is preserved in this repository.
