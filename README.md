# HungerGame

A Minecraft Hunger Games plugin for Paper 1.21.

## Commands

All commands use the `/hg` base command:

| Command | Description | Permission |
|---------|-------------|------------|
| `/hg createparty` | Create a new party | None |
| `/hg join <arena>` | Join an arena | None |
| `/hg start <arena>` | Start a game | None |
| `/hg leave` | Leave current game | None |
| `/hg createarena <name>` | Create a new arena | `hungergame.admin` |
| `/hg deletearena <name>` | Delete an arena | `hungergame.admin` |
| `/hg editarena <name>` | Enter arena edit mode | `hungergame.admin` |
| `/hg readyarena <name>` | Mark arena as ready | `hungergame.admin` |
| `/hg listarenas` | List all arenas | `hungergame.admin` |
| `/hg startitem` | Give yourself the start item | `hungergame.admin` |

## Building

```bash
./gradlew build
```

The compiled JAR will be in `build/libs/`.
