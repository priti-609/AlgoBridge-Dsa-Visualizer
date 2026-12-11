# DSA Visualizer, now with Gemini AI

A JavaFX desktop app that **shows** data structures and algorithms running step by step, and now also **explains** them with Google's Gemini AI: step-by-step explanations, complexity analysis, a Java code reviewer, algorithm comparison and a DSA learning chat.

- Visualizers: Array, Stack, Queue, Linked List, Binary Search Tree, 5 sorting and 2 searching algorithms, with playback controls, pseudocode highlighting and light/dark themes.
- AI Assistant: Explain, Complexity, Review code, Compare, Ask (see below).

## Run it in 2 steps

You only need a **JDK 21 or newer** ([free download](https://adoptium.net)). Maven is downloaded for you if you do not have it.

```bash
git clone https://github.com/<your-user>/<your-repo>.git
cd <your-repo>
./run.sh          # macOS / Linux      (Windows: run.bat)
```

The first run downloads JavaFX and takes about a minute. After that it starts in seconds.
If `./run.sh` is not executable, use `bash run.sh`.

**The visualizers work immediately, with no key.** To switch the AI features on, add a free Gemini key (30 seconds):

1. Create a key at <https://aistudio.google.com/apikey>.
2. Copy `.env.example` to `.env` and paste the key after `GEMINI_API_KEY=`, then run `./run.sh` again.

`.env` is listed in `.gitignore`, so the key can never be committed. You can also set the `GEMINI_API_KEY` environment variable yourself instead of using `.env`.

## AI features

Open **AI Assistant** in the sidebar, or press **Explain with AI** on the Sorting and Searching pages.

| Mode | What you get |
|---|---|
| Explain | The core idea, numbered steps in plain language, a worked example, common mistakes |
| Complexity | Best / average / worst time and space, the reasoning, and an example with real numbers |
| Review code | Paste Java code; get errors, warnings and tips (with line numbers and fixes) and an improved version |
| Compare | Two algorithms side by side: how they work, time, space, when to use each, and a verdict |
| Ask | A chat tutor for any DSA question, with follow-ups |

Requests run in the background with a loading animation and a Cancel button. Network failures, bad keys, rate limits, timeouts and blocked answers each show a clear message instead of crashing.

## Configuration

| Variable | Meaning | Default |
|---|---|---|
| `GEMINI_API_KEY` | Your key (`GOOGLE_API_KEY` also works) | none: AI shows a setup hint |
| `GEMINI_MODEL` | Gemini model to use | `gemini-3.8-flash` |

If a model name is ever retired by Google, set `GEMINI_MODEL` to a current one (see <https://ai.google.dev/gemini-api/docs/models>); no code change is needed.

## Security and privacy

- The key is read **only** from the environment (or the git-ignored `.env`). It is never in the source, never written to disk by the app, never logged, and is removed from every error message.
- It is sent to Google in the `x-goog-api-key` header, not in the URL.
- When you use an AI feature, the text you type or paste (algorithm name, code, question) is sent to Google's Gemini API. Do not paste confidential code.

## Run without the script

```bash
mvn javafx:run      # run
mvn test            # tests (no key or network needed)
```

## Project layout

```
src/main/java/com/dsavisualizer/
  ai/               Gemini client (java.net.http), prompts, typed results, error handling
  controller/       one controller per page; AiAssistantController is the new AI page
  visualization/    reusable UI parts; AiCards, AiLoadingView, ChatView, MarkdownView are new
  algorithms/ model/ service/ util/   unchanged visualizer logic
src/main/resources/css/               base.css (AI styles appended) + light and dark themes
```

## Troubleshooting

| Problem | Fix |
|---|---|
| "Java 21 or newer is required" | Install a JDK 21+ from <https://adoptium.net> and open a new terminal |
| AI page says no key found | Check `.env` is next to `run.sh` and contains `GEMINI_API_KEY=...` (no spaces around `=`) |
| "API key problem" | The key is invalid or restricted; create a new one in Google AI Studio |
| "Slow down a little" | Free-tier rate limit; wait a minute |
| "Model not found" | Set `GEMINI_MODEL` to a model your key can use |
| Offline / proxy | Check your connection; corporate proxies may block `generativelanguage.googleapis.com` |
| No window on a server | JavaFX needs a desktop display |
