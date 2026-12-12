# 01: Profile onboarding: extract, save, get

**What to build:** The candidate submits their Base CV as plain text, plus optional free-form notes, and gets back a typed draft Profile extracted by an agent. Nothing is saved yet. They review it, save it, and can fetch the saved Profile at any time. This ticket also lays the foundations every later ticket relies on: SQLite storage, per-step model configuration, the HTTP-level test harness with a scripted fake model, and the opt-in `live` test tag. See the spec at `.scratch/job-application-copilot/spec.md`.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [x] Submitting a Base CV plus optional notes returns a draft Profile with contact, summary, roles with Achievements, skills, education, certifications and projects, and nothing is saved
- [x] Every role, Achievement, skill and project in the draft has a stable id
- [x] Saving a Profile stores it in SQLite (as a single JSON document) via `JdbcClient`, and fetching returns exactly what was saved
- [x] Fetching before any Profile is saved returns a not-found error
- [x] Each model step's model is configurable in application configuration, with the extraction step defaulting to Sonnet 5.5, and the API key comes from the environment
- [x] The test harness runs the full context through MockMvc with a scripted fake model keyed by step, a temporary SQLite file, and no network calls
- [x] One `live` test runs extraction against the real model, excluded by default and run only on explicit opt-in with an API key present
