<div align="center">

# DSA Visualizer + Gemini AI Tutor

**Watch data structures and algorithms run step by step, then ask an AI tutor to explain them.**

![Java 21](https://img.shields.io/badge/Java-21-orange)
![JavaFX 21](https://img.shields.io/badge/JavaFX-21-7c3aed)
![Maven](https://img.shields.io/badge/build-Maven-blue)
[![CI](https://github.com/priti-609/AlgoBridge-Dsa-Visualizer/actions/workflows/ci.yml/badge.svg)]([https://github.com/YOUR-USERNAME/YOUR-REPO/](https://github.com/priti-609/AlgoBridge-Dsa-Visualizer/)actions)

## Application Screenshots

### Login Page
![Login Page](Screenshots/Screenshots_1.png)

### Dashboard
![Dashboard](Assets/screenshots/dashboard.png)

### Resume Editor
![Resume Editor](Assets/screenshots/resume-editor.png)

### Resume Checker
![Resume Checker](Assets/screenshots/resume-checker.png)

### AI Analyzer
![Resume Analyzer](Assets/screenshots/ai-analyzer.png)

</div>

## Run it in 2 steps

Requires **JDK 21+** ([download](https://adoptium.net/)). Maven is downloaded automatically. The first run downloads JavaFX and takes about a minute.

```bash
git clone https://github.com/YOUR-USERNAME/YOUR-REPO.git
cd YOUR-REPO && ./run.sh        # Windows: run.bat
```

The visualizers work right away. To turn on the AI features, get a free key at [Google AI Studio](https://aistudio.google.com/apikey), copy `.env.example` to `.env` and paste it after `GEMINI_API_KEY=`.

## Features

- **Visualizers:** Array, Stack, Queue, Linked List, BST, 5 sorting and 2 searching algorithms, with playback controls and light/dark themes.
- **AI Assistant** (sidebar, or "Explain with AI" on the Sorting and Searching pages):

| Mode | What you get |
|---|---|
| Explain | Idea, steps, worked example, common mistakes |
| Complexity | Best / average / worst time and space, with reasoning |
| Review code | Paste Java code, get issues with line numbers, fixes and an improved version |
| Compare | Two algorithms side by side, with a verdict |
| Ask | Chat with a DSA tutor |

<img src="docs/explain.png" alt="AI Assistant" width="760">

## Under the hood

- Gemini calls use `java.net.http` and run on background threads, so the UI never freezes. Requests can be cancelled.
- Answers come back as JSON, are parsed into typed results and shown as cards.
- Errors (bad key, rate limit, offline, timeout, blocked answer) show clear messages instead of crashing.
- The client is unit-tested against a local mock server: `mvn test` needs no key or network.

```
src/main/java/com/dsavisualizer/
  ai/             Gemini client, prompts, results, errors
  controller/     one controller per page
  visualization/  reusable UI parts and AI cards
  algorithms/ model/ service/ util/
```

## Configuration

| Variable | Purpose | Default |
|---|---|---|
| `GEMINI_API_KEY` | Your Gemini key | none (AI shows a setup hint) |
| `GEMINI_MODEL` | Model to use. Change it if Google retires the default | `gemini-3.8-flash` |

## Security and privacy

- The key is read only from the environment or the git-ignored `.env`. It is never in the source or logs, and is sent in a header, not the URL. Never commit `.env`.
- When you use an AI feature, the text you enter (algorithm name, code, question) is sent to Google's Gemini API. Don't paste confidential code.

## Troubleshooting

| Problem | Fix |
|---|---|
| "Java 21 or newer is required" | Install JDK 21+ and open a new terminal |
| AI page says no key found | Put `.env` next to `run.sh` with `GEMINI_API_KEY=...` (no spaces around `=`) |
| "API key problem" | The key is invalid; create a new one |
| "Slow down a little" | Free-tier rate limit; wait a minute |
| "Model not found" | Set `GEMINI_MODEL` to a current model |

AI answers can be wrong, so check anything important.

## Author

**YOUR NAME** · [LinkedIn](https://www.linkedin.com/in/YOUR-PROFILE) · [GitHub](https://github.com/YOUR-USERNAME) · your.email@example.com
