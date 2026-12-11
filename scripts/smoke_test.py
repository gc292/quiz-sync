"""Check the packaged server without starting Swing clients."""

import os
from pathlib import Path
import subprocess


def main():
    root = Path(__file__).resolve().parents[1]
    classpath = os.pathsep.join(("target/classes", "target/lib/*"))
    result = subprocess.run(
        ["java", "-cp", classpath, "server.ServerMain"],
        input="new 2 2 5\nlist\nquit\n",
        text=True,
        capture_output=True,
        cwd=root,
        timeout=20,
        check=True,
    )
    output = result.stdout + result.stderr
    for expected in (
        "Servidor ligado na porta 2424",
        "Jogo criado com código:",
        "Código:",
        "Servidor terminado.",
    ):
        if expected not in output:
            raise AssertionError(f"Missing server output: {expected}\n{output}")
    print("Server startup, quiz loading, game creation, listing and shutdown passed.")


if __name__ == "__main__":
    main()
