[🇧🇷 Leia em Português](README.md)

# Personal Assistant (Routine & Finance)

A local desktop/web application for daily routine management, personal finance tracking, and AI orchestration via
**Ollama**. Everything runs locally on your machine, keeping your data and conversations under your control.

## Features

- **Tasks Panel:** Task scheduling with automatic category creation and color assignment (free input or suggestions),
  completion tracking, and historical filtering by **day** (`dd/MM/yyyy`) or **full month** (`MM/yyyy`).
- **Finance Panel:** Monthly budget tracking, entries (Fixed Expense, Variable Expense, and Extra Income), real-time
  balance summary, entry deletion, and historical filtering by **month/year** (`MM/yyyy`).
- **Coordinator Agent (Local AI):** Chat in natural language via **Ollama** to schedule tasks, check pending items, and
  log or analyze expenses.

## Getting Started (Choose Your Profile)

| Profile                     | What You Need                                                                                | Guide                                                 |
|:----------------------------|:---------------------------------------------------------------------------------------------|:------------------------------------------------------|
| **End User**                | Simply download the ready-to-use executable (`.zip`), set up Ollama, and use it daily.       | [User Guide (PT-BR)](docs/GUIA_USUARIO.md)            |
| **Developer / Contributor** | Clone the source code, run in dev mode, compile, and package the executable with `jpackage`. | [Developer Guide (PT-BR)](docs/GUIA_DESENVOLVEDOR.md) |

## Download Executable (Windows)

If you don't want to compile the code, go to the **[Releases](../../releases)** tab of this repository, download the
latest `.zip` file (e.g., `PersonalAssistant-v1.0.0-windows.zip`), extract it, and run `PersonalAssistant.exe`.

> **Prerequisite:** Install [Ollama](https://ollama.com/download) and run `ollama pull llama3:latest` once in your
> terminal before launching the app.

## Tech Stack

- **Backend:** Java 21, Quarkus, Hibernate ORM with Panache, H2 Database
- **Frontend:** Qute Templates, HTMX 2.0, Tailwind CSS
- **Local AI:** Ollama (`llama3:latest` by default)
- **Packaging:** Maven + `jpackage` (Windows App Image)

## License

This project is open-source for study, personal use, and collaboration.