# IsKahoot

Distributed multiplayer quiz game inspired by Kahoot, developed in Java using a client-server architecture with TCP sockets, multithreading, custom synchronization primitives, and a Swing graphical interface.

---

# Features

* Multiplayer quiz system
* Dynamic game creation through server TUI
* Multiple simultaneous games
* Team-based gameplay
* Individual and team question modes
* Bonus points for fastest answers
* Real-time scoreboard updates
* JSON-based quiz loading
* Swing graphical user interface
* Dedicated thread per client
* Dedicated thread per game
* ThreadPool for limiting concurrent games
* Custom synchronization mechanisms:

  * ModifiedCountdownLatch
  * ModifiedBarrier

---

# Concurrency Concepts Used

* Threads
* Synchronization with `synchronized`
* `wait()` / `notifyAll()`
* Custom CountdownLatch
* Custom Barrier
* ThreadPool (`ExecutorService`)
* Shared state protection
* Concurrent client handling

---

# Technologies

* Java 25
* Maven
* TCP Sockets
* Swing
* Gson

---

# Project Structure

```text
src
├── main
│   ├── java
│   │   ├── client
│   │   ├── concurrency
│   │   ├── config
│   │   ├── messages
│   │   ├── model
│   │   ├── parser
│   │   └── server
│   │
│   └── resources
│       └── quizzes.json
│
└── test
    └── java
```

---

# Architecture Overview

## Server

The server is responsible for:

* Managing active games
* Accepting client connections
* Validating usernames and teams
* Coordinating game execution
* Synchronizing rounds and scoreboards

Each connected player is handled by a dedicated `DealWithClient` thread.

Each game is managed independently by a `GameHandler`.

---

## GameState

Each game is represented by a `GameState`, which stores:

* Players
* Teams
* Connected clients
* Current question
* Answers
* Synchronization primitives
* Game status

---

## Client

The client:

* Connects to the server
* Receives questions and scoreboards
* Sends answers
* Displays the GUI and timer

Communication is performed using Java object streams.

---

# Build

Compile the project with Maven:

```bash
mvn clean package
```

---

# Run Server

```bash
java -cp target/classes server.ServerMain
```

---

# Run Client

```bash
java -cp target/classes client.ClientMain <IP> <PORT> <GAME_CODE> <TEAM> <USERNAME>
```

Example:

```bash
java -cp target/classes client.ClientMain localhost 2424 ABC123 A Guilherme
```

---

# Server Commands

Inside the server terminal:

## Create new game

```text
new <numberOfTeams> <playersPerTeam> <numberOfQuestions>
```

Example:

```text
new 2 2 5
```

---

## List active games

```text
list
```

---

## Shutdown server

```text
quit
```

---

# Quiz File

Quiz questions are stored in:

```text
src/main/resources/quizzes.json
```

Questions are loaded dynamically using Gson.

---

# Game Logic

## Individual Questions

* Players answer independently
* First players to answer receive bonus points
* Round ends when:

  * all players answer
  * or timeout expires

Synchronization is implemented using a custom `ModifiedCountdownLatch`.

---

## Team Questions

* Players answer individually
* Team score is only calculated after:

  * all team members answer
  * or timeout expires

Synchronization is implemented using a custom `ModifiedBarrier`.

---

# ThreadPool

The server uses a fixed thread pool:

```java
Executors.newFixedThreadPool(MAX_RUNNING_GAMES)
```

This limits the number of simultaneously running games to 5.

Additional games remain queued until a thread becomes available.

---

# Class Diagram

![Class Diagram](lib/Class_Diagrams/Class_Diagram_19-5-26.png)

---

# Author

Guilherme Caria
