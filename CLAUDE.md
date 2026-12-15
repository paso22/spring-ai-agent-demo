## Coding standards

Follow `CODING_STANDARDS.md` when writing code; `/code-review` enforces it.

## Commits

Ask before every commit. Write the message as 1-2 plain sentences with no attribution lines.

## Spring AI Agent

Spring AI Agent 0.8.0 is incubating and unlikely to match what you remember. Before using an API this repo doesn't already use, read its source: `~/.m2/repository/org/springframework/experimental/ai/spring-ai-agent/0.8.0/spring-ai-agent-0.8.0-sources.jar` (if it's missing, run `./mvnw dependency:sources`).

## Agent skills

### Issue tracker

Issues and specs live as local markdown files under `.scratch/<feature>/`. See `docs/agents/issue-tracker.md`.

### Triage labels

Default five-role vocabulary (needs-triage, needs-info, ready-for-agent, ready-for-human, wontfix), recorded as a `Status:` line in each issue file. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: one `GLOSSARY.md` + `docs/adr/` at the repo root. See `docs/agents/domain.md`.
