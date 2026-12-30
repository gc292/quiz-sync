# QuizSync

[![Build](https://github.com/gc292/quiz-sync/actions/workflows/build.yml/badge.svg)](https://github.com/gc292/quiz-sync/actions/workflows/build.yml)
![Java 25](https://img.shields.io/badge/Java-25-B54A21)
![Swing GUI](https://img.shields.io/badge/Swing-GUI-355C91)
![TCP Sockets](https://img.shields.io/badge/TCP-Sockets-176557)

A multiplayer team quiz built with **Java, TCP sockets and Swing**. Each player
connects to a game by code. The server runs up to five games concurrently,
each with its own 15-second rounds and live scoreboard.

![A timed question in the Swing client](docs/images/quiz-round.png)

## How rounds stay in sync

Each connection has its own handler. A game starts when all seats are filled
and a worker is available. Additional full games wait in the executor queue.

Rounds alternate between two scoring rules.

| Round | Scoring | Synchronization |
| --- | --- | --- |
| Individual | The first two submissions earn double points if correct. | A [countdown latch](src/main/java/concurrency/ModifiedCountdownLatch.java) assigns multipliers in submission order. |
| Team | The team earns double points if everyone answers correctly. | A [barrier per team](src/main/java/concurrency/ModifiedBarrier.java) holds answer handlers until all teammates respond or time runs out. |

In both modes, the [game loop](src/main/java/server/GameHandler.java) waits
on the latch until all answers arrive or the deadline expires. It then releases
any remaining team barriers, scores the round and broadcasts the scoreboard.
Both synchronization primitives use Java monitors with `wait()` and `notifyAll()`.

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

## Build and run

Use **JDK 25** and Maven. Run commands from the repository root, since the server
reads the quiz JSON from `src/main/resources/quizzes.json`.

```bash
git clone https://github.com/gc292/quiz-sync.git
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
bounded. Run the game on a trusted network.
