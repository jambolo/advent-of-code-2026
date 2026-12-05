# CLAUDE.md

## Project

- Advent of Code 2026 (daily December programming puzzles).
- Kotlin 2.4.21, JDK 25, Gradle 9.9.3 (multi-project, Kotlin DSL).
- Bootstrapped inline; no language skill, no CI.

## Layout

```text
├── build.gradle.kts      # shared config for all subprojects
├── settings.gradle.kts   # auto-includes dayNN directories
├── common/src/main/kotlin/Aoc.kt
└── dayNN/
    ├── build.gradle.kts  # empty
    ├── src/main/kotlin/Main.kt
    ├── input.txt         # gitignored
    └── example.txt
```

Structure: one Gradle subproject per day with a shared module. The official
[JetBrains template](https://github.com/kotlin-hands-on/advent-of-code-kotlin-template)
is a single project with flat `src/DayNN.kt`; this layout deviates to isolate days.

## New day

- Copy `day01/` to `dayNN/` (zero-padded), empty the input files.
- In `Main.kt`, change the day number passed to `setup`.
- No registration needed.
- Do not commit.

## Run

```sh
./gradlew -q :day01:run --args="--part 2 --example"
```

## Common library (`package aoc`)

- `setup(day, args): Setup(day, part, inputFile)`
- `readText`, `readLines`, `readInts`, `readCharGrid`, `readIntGrid` (each takes a path)

## Inputs

- `input.txt` is gitignored; `example.txt` is committed.
