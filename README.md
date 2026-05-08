# IsKahoot

Multiplayer quiz game inspired by Kahoot, developed in Java using a client-server architecture with TCP sockets and Swing GUI.

---

# Features

- Multiplayer quiz system
- Dynamic game creation
- Team-based gameplay
- Individual and team questions
- Bonus points for fastest answers
- Real-time scoreboard
- Multiple simultaneous games
- Swing graphical interface
- Multithreaded server architecture

---

# Technologies

- Java 25
- Maven
- TCP Sockets
- Swing
- Gson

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

# Maven Dependency Management

Dependencies are automatically handled through Maven.

No manual jar configuration is required.

---

# Quiz File

Quiz questions are stored in:

```text
src/main/resources/quizzes.json
```

---

# Class Diagram

![Class Diagram](lib/Class_Diagrams/Class_Diagram_7-5-26.png)

---

# Author

- Guilherme Caria
