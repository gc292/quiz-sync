# Manual multiplayer checks

Build with `mvn clean package` and start the server as shown in the
[README](../README.md#build-and-run). These scenarios require a graphical desktop.

## Four players

1. Enter `new 2 2 5` in the server terminal and copy the generated code.
2. Start two clients in team A and two in team B, with distinct usernames.
3. Check that the first round starts only when the fourth client joins.
4. Answer a mix of correct and incorrect options. Check the team totals after
   each round, including the first-answer bonus in individual rounds.
5. Leave a question unanswered and check that play continues after the deadline.
6. Finish the quiz and check the final scoreboard.

`TestFourClients` can open all four clients, after editing its `GAME_CODE`.
The normal client commands avoid changing source files.

## Duplicate username

Create a game with spare places and connect a client. Attempt another connection
with the same username. The second connection should be rejected.
`TestDuplicateUsername` is a launcher for this scenario; its game code is hardcoded
and must be updated for the current server session.

## Executor queue

Create six games with `new 1 1 2`, then connect one player to each. Five should
start while the sixth waits. Complete one active game and check that the queued
game starts. `TestSixGamesThreadPool` launches these connections after its array
of game codes is updated.

The Maven build compiles these launchers but does not execute their `main`
methods as automated tests. The CI smoke check covers server commands only.
