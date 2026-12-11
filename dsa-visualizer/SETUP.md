# Setup details

See README.md for the 2-step quick start. This page covers the manual alternatives.

## Requirements
- JDK 21+ (Temurin recommended). Check with `java -version`.
- Maven 3.9+ (optional: `run.sh` / `run.bat` download a private copy into `.tools/` if `mvn` is missing).
- Dependencies (from `pom.xml`, downloaded automatically): JavaFX 21.0.2 (controls), Gson 2.13.1, JUnit 5 (tests only).

## Setting the key without .env
- macOS / Linux (current terminal): `export GEMINI_API_KEY="your-key"`; persist it in `~/.zshrc` or `~/.bashrc`.
- Windows (persistent): `setx GEMINI_API_KEY "your-key"`, then open a **new** terminal / restart the IDE.
- IntelliJ / Eclipse: add `GEMINI_API_KEY` under Run Configuration > Environment variables. Main class: `com.dsavisualizer.Main`.

## Changing the model
`GEMINI_MODEL=<model-code>` (env var or `.env`). Default: `gemini-3.8-flash`.
