# Contributing

Contributions are welcome — bug reports, ideas, and pull requests alike.

## Prerequisites

| Tool | Version | Notes |
|---|---|---|
| Java | 25 | [Temurin](https://adoptium.net) recommended |
| Maven | via `./mvnw` | no local install needed |
| Ollama | latest | [ollama.ai](https://ollama.ai) |
| Model | `qwen2.5-coder:3b` | `ollama pull qwen2.5-coder:3b` |

## Local Setup

```bash
git clone https://github.com/mgoericke/agentic-coding-assistant.git
cd agentic-coding-assistant

# Copy and adjust environment config
cp .env.template .env

# Start in dev mode (hot reload)
./mvnw quarkus:dev
```

Open [http://localhost:8090](http://localhost:8090).

To use an OpenAI-compatible endpoint (e.g. LM Studio) instead of Ollama:

```bash
./mvnw quarkus:dev -Popenai
```

## Running Tests

```bash
# Unit tests
./mvnw test

# Integration tests (requires running Ollama)
./mvnw verify -DskipITs=false
```

## Project Structure

```
src/main/java/de/markserver/agentic/coding/
  ├── boundary/   WebSocket and REST endpoints — thin boundaries only
  └── control/    Pipeline, agents, listener — all business logic lives here
```

Keep boundaries thin. Pipeline logic belongs in `control/`, not in `boundary/`.

## Submitting Changes

1. **Open an issue first** for anything beyond a small bug fix — saves everyone time
2. Fork the repo and create a branch: `git checkout -b feature/your-idea`
3. Make your changes — keep commits focused and atomic
4. Run `./mvnw verify` and confirm it passes
5. Open a pull request with a clear description of what and why

## Code Conventions

- Java 25 — use modern language features where they improve readability
- No framework magic beyond what Quarkus and LangChain4j already provide
- Agent interfaces in `CodingAgents` — one inner interface per agent role
- Scope keys are the contract between agents — document any new keys in the PR

## Ideas Welcome

Check the [Roadmap](README.md#roadmap) for planned extensions. If you want to work on one, comment on the relevant issue or open a new one so we can coordinate.
