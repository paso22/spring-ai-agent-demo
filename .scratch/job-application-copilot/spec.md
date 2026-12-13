# Spec: Job Application Copilot

Status: ready-for-agent

Vocabulary follows `GLOSSARY.md`. Respects ADR-0001 (the Profile is the source of truth) and ADR-0002 (the Tailored CV is a plan rendered by code).

## Problem Statement

Applying for jobs well is slow. For every Job Posting the candidate has to work out how well they actually fit, rework their CV to emphasise the relevant experience, and write a Cover Letter, all without overstating anything. Generic AI writing tools make the first draft quick, but they happily invent experience: a title becomes "Senior", dates shift, a skill the candidate has never used appears. The candidate then has to proofread every line against their own history. They also keep re-pasting the same CV, which is itself a trimmed summary, so experience they left off it can never be used even when a posting asks for exactly that.

The candidate also wants this project to be a realistic way to learn Spring AI Agent: typed agents, graph orchestration, parallel nodes, guardrails, human-in-the-loop interrupts, durable checkpoints and streaming.

## Solution

A single-user system, run locally and driven over a REST API, that keeps one stored **Profile** of the candidate's facts and produces honest application documents from it.

- **Onboarding**: the candidate submits a Base CV, plus optional notes about things not on it. An extraction agent turns this into a draft Profile, which the candidate reviews, edits and saves. Later, they can edit the Profile directly or describe a change in plain words (a **Profile Amendment**). An agent proposes that change and the candidate confirms it.
- **Applying**: the candidate submits a Job Posting, which starts an **Application**. The system produces a **Fit Report**: each **Requirement** in the posting marked Met, Partial or Missing, with evidence from the Profile, and an overall **Verdict**. On a Weak Verdict it pauses and asks whether to continue.
- It then drafts a **Tailored CV** and a **Cover Letter** in parallel. The Cover Letter text streams live. The Tailored CV is assembled by code from a plan the model writes, so employers, titles and dates are always copied exactly from the Profile.
- A **guardrail** checks the **Drafts** for **Violations** (claims the Profile doesn't support). When it finds any, it automatically regenerates up to twice.
- The system then pauses for the candidate, who approves, rejects with **Feedback** (which regenerates the Drafts), or abandons the Application.
- Pauses survive a restart. Every Application records how long each step took and how many tokens it used.

## User Stories

### Profile onboarding

1. As a candidate, I want to submit my Base CV as plain text, so that I don't have to type my career history into a form.
2. As a candidate, I want to add free-form notes alongside my Base CV, so that experience I left off my CV still ends up in my Profile.
3. As a candidate, I want the system to return a draft Profile without saving it, so that I can check the extraction before it becomes the source of truth.
4. As a candidate, I want the draft Profile to split my history into contact details, summary, roles, Achievements, skills, education, certifications and projects, so that each fact can be used and checked on its own.
5. As a candidate, I want every role, Achievement, skill and project to have a stable id, so that generated documents and Fit Reports can point to exactly which fact they rely on.
6. As a candidate, I want to correct the draft Profile before saving it, so that extraction mistakes don't spread into every Application.
7. As a candidate, I want to save my Profile once and reuse it for every Application, so that I never re-paste my CV.
8. As a candidate, I want to fetch my current Profile at any time, so that I can see exactly what the system believes about me.
9. As a candidate, I want a clear error when I start an Application before I have saved a Profile, so that I understand onboarding comes first.

### Profile editing

10. As a candidate, I want to replace my Profile with an edited version, so that I can make precise changes by hand.
11. As a candidate, I want ids of existing items kept when I edit my Profile, so that past Applications and Fit Reports still point to the right facts.
12. As a candidate, I want to describe a change in plain words (a Profile Amendment), such as "add that I led a team of 4 at Acme in 2023", so that I don't have to edit JSON for small additions.
13. As a candidate, I want a Profile Amendment to come back as a proposal with a short human-readable list of changes, so that I can see what will change before it does.
14. As a candidate, I want a Profile Amendment to apply only when I confirm it, so that a misunderstood instruction never silently changes my source of truth.
15. As a candidate, I want to be able to ignore a proposed Profile Amendment, so that I can just try again with clearer wording.

### Starting an Application

16. As a candidate, I want to start an Application by submitting a Job Posting as plain text, so that I can use any posting I find.
17. As a candidate, I want starting an Application to return its id immediately while the work continues in the background, so that I'm not stuck waiting on a long request.
18. As a candidate, I want to have several Applications in progress at the same time, so that I can work through multiple postings in one sitting.
19. As a candidate, I want to list all my Applications with their current state, so that I can see what is waiting for me.
20. As a candidate, I want to open a single Application and see its state, Fit Report, current Drafts, any Violations and its history of Feedback, so that I have the full picture in one place.

### Fit Report

21. As a candidate, I want the Fit Report to list each Requirement the Job Posting asks for, so that I can see how the system read the posting.
22. As a candidate, I want each Requirement marked Met, Partial or Missing, so that I know where I stand on each one.
23. As a candidate, I want each Met or Partial Requirement to cite the Profile items that support it, so that I can verify the judgement myself.
24. As a candidate, I want an overall Verdict of Strong, Moderate or Weak with a short rationale, so that I can decide quickly whether the posting is worth pursuing.
25. As a candidate, I want no numeric score, so that I'm not misled by false precision.

### Weak Verdict gate

26. As a candidate, I want the Application to pause when the Verdict is Weak, so that the system doesn't spend time and tokens drafting for a posting I may not want.
27. As a candidate, I want to choose to continue a paused Weak Application, so that I can still apply when I have reasons the Fit Report can't see.
28. As a candidate, I want to abandon a paused Weak Application, so that it's closed and out of my way.
29. As a candidate, I want Strong and Moderate Applications to go straight to drafting, so that good matches need no extra step.

### Drafting

30. As a candidate, I want the Tailored CV and Cover Letter drafted at the same time, so that I get results sooner.
31. As a candidate, I want the Tailored CV to include only the roles, Achievements and skills relevant to the Job Posting, so that it's focused.
32. As a candidate, I want the Tailored CV to be able to use Profile facts that weren't on my Base CV, so that relevant experience I cut for space can come back.
33. As a candidate, I want Achievements in the Tailored CV reworded to match the posting's language, so that my CV speaks to what the employer asked for.
34. As a candidate, I want employers, job titles and dates in the Tailored CV copied exactly from my Profile, so that they can never be wrong.
35. As a candidate, I want the Tailored CV in Markdown, so that I can paste or convert it easily.
36. As a candidate, I want a Cover Letter of about 250–400 words in Markdown, addressed to the posting's employer, so that it's ready to adapt and send.
37. As a candidate, I want the Cover Letter to be allowed to mention Partial or Missing Requirements honestly ("keen to grow in X"), so that I can address gaps without lying.
38. As a candidate, I want to watch the Cover Letter text appear as it's generated, so that I see progress instead of waiting blind.
39. As a candidate, I want progress events (such as "Fit Report ready", "Drafts ready", "awaiting decision") on the same live stream, so that I know when to act.
40. As a candidate, I want each drafting round to use my current Profile, so that a fact I just added through a Profile Amendment appears in the regenerated Drafts.

### Guardrail

41. As a candidate, I want every Profile id referenced by the Tailored CV checked for existence, so that the model can't cite facts that don't exist.
42. As a candidate, I want every reworded Achievement checked against its original, so that a rewrite never claims more than I did (for example, adding "led a team").
43. As a candidate, I want the Cover Letter checked against my Profile, so that its free prose doesn't make unsupported claims.
44. As a candidate, I want the Cover Letter flagged if it claims a Requirement the Fit Report marked Missing, so that gaps are never presented as strengths.
45. As a candidate, I want each Violation to state the claim and why it's unsupported, so that I can judge it myself.
46. As a candidate, I want Drafts with Violations regenerated automatically, with the Violations passed in as corrections, up to two times, so that most problems fix themselves before I see them.
47. As a candidate, I want to be shown any Violations that remain after the retries, so that I decide rather than the system getting stuck.
48. As a candidate, I want guardrail checks to apply against the same Profile version used for that drafting round, so that the checks are consistent.

### Decision

49. As a candidate, I want the Application to pause for my decision once the Drafts are ready, so that nothing is considered final without me.
50. As a candidate, I want to approve the Drafts, so that the Application ends in the Approved state with its documents ready.
51. As a candidate, I want to reject the Drafts with Feedback, so that both documents are regenerated with my guidance.
52. As a candidate, I want no limit on how many times I reject with Feedback, so that I can refine until I'm satisfied.
53. As a candidate, I want to abandon an Application at any pause, so that I can stop pursuing a posting.
54. As a candidate, I want a clear error when I send a decision that doesn't fit the Application's current state (for example, approving while it's still drafting), so that I don't corrupt its flow.
55. As a candidate, I want Approved and Abandoned Applications to stay viewable, so that I can find documents I prepared earlier.

### Durability and observability

56. As a candidate, I want a paused Application to survive the system being restarted, so that I can come back to it the next day.
57. As a candidate, I want a resumed Application to continue exactly where it paused, without repeating finished steps, so that I don't pay for the same work twice.
58. As a candidate, I want each Application to show the duration and token usage of every step, so that I can see where time and money go.
59. As a candidate, I want each Application to show total token usage, so that I know what one Application costs.

### Configuration and learning

60. As a candidate, I want to configure which model each step uses, so that I can trade quality against cost.
61. As a candidate, I want generation steps to default to a strong model and judging steps to a cheaper one, so that the defaults are sensible.
62. As a developer learning Spring AI Agent, I want the Application flow built as a type-safe graph with typed inputs and outputs at every step, so that I practise the framework's core abstraction.
63. As a developer learning Spring AI Agent, I want the build to exercise conditional edges, parallel nodes, a retry loop, interrupts with resume, checkpoints, streaming and a listener, so that the project covers the framework's key features.
64. As a developer, I want the full test suite to run without calling the real model, so that tests are fast, free and deterministic.
65. As a developer, I want a small set of opt-in live tests against the real model, so that I can confirm the prompts actually work.

## Implementation Decisions

### Modules

- **Profile module**: owns the Profile record and its storage. Interface: extract a draft from a Base CV plus notes (not saved), get the current Profile, replace it, propose a Profile Amendment, confirm a Profile Amendment. Hides id assignment and the fact that the Profile is stored as one JSON document.
- **Application module**: owns Applications and their lifecycle. Interface: start (from Job Posting text), list, get, decide (continue / approve / reject with Feedback / abandon), and a stream of events. Hides the agent graph, background execution, checkpointing and resuming.
- **Application graph**: the Spring AI Agent graph that runs one Application: fit analysis → Weak gate → parallel drafting → render → guardrail → retry or decision → end. Built as a typed graph composing typed subagents and deterministic nodes.
- **Agents**: one typed agent per model step, each with its own instructions and configured model:
  - Profile extraction: Base CV + notes → Profile
  - Profile Amendment: Profile + instruction → proposed Profile + change list
  - Fit analysis: Profile + Job Posting → Fit Report
  - Tailoring: Profile + Job Posting + Fit Report (+ Feedback/corrections) → Tailored CV plan
  - Cover Letter: Profile + Job Posting + Fit Report (+ Feedback/corrections) → Cover Letter text, streamed
  - Achievement faithfulness judge: original Achievement + reworded text → verdict + reason
  - Cover Letter judge: Profile + Fit Report + Cover Letter → list of Violations
- **Tailored CV renderer** (pure): Profile + Tailored CV plan → Markdown. Copies employer, title and dates from the Profile; uses only the plan's choice of items and reworded Achievement text (ADR-0002).
- **Guardrail**: runs three layers in order and returns a list of Violations: (1) deterministic check that every id in the plan exists in the Profile, (2) the faithfulness judge for each reworded Achievement, (3) the Cover Letter judge.
- **Usage listener**: an agent listener that records per-step duration and token usage against the Application.
- **REST API layer**: thin controllers over the Profile and Application modules, plus the Server-Sent Events endpoint.

### Domain shapes (decisions, not code)

- **Profile**: contact, summary, roles (employer, title, start, end or current, Achievements), skills (name, optional years), education, certifications, projects (name, description, technologies). Roles, Achievements, skills and projects have stable ids. Existing ids are kept when the Profile is replaced or amended; new items get new ids.
- **Fit Report**: list of Requirements (text, status Met/Partial/Missing, evidence Profile ids), Verdict (Strong/Moderate/Weak), rationale.
- **Tailored CV plan**: ordered roles to include (role id, chosen Achievements each as source Achievement id + reworded text), chosen skill ids, chosen project ids, and an optional tailored summary line.
- **Violation**: which document, the offending claim, the reason it's unsupported, and the source id where applicable.
- **Application states**: Analyzing, AwaitingWeakFitDecision, Drafting, Checking, AwaitingDecision, Approved, Abandoned, and Failed for unrecoverable errors. Approved and Abandoned are end states.

### Flow rules

- On a Weak Verdict the graph interrupts, waiting for continue or abandon. Strong or Moderate continue automatically.
- Tailoring and the Cover Letter run in a parallel node with an all-branches selection policy. Each branch receives only the Profile, the Job Posting, the Fit Report and any Feedback or corrections.
- Each drafting round reads the current Profile. The Fit Report is not recalculated. The guardrail checks against the Profile version used for that round.
- If Violations are found, regenerate with the Violations passed as corrections, up to 2 automatic retries per drafting round. After that, go to the decision interrupt with the remaining Violations attached.
- Decision interrupt: approve → Approved; reject + Feedback → a new drafting round (resetting the retry counter), with no cap; abandon → Abandoned.
- A decision that doesn't match the current state is rejected with a client error.

### API contract (resource level)

- Profile: extract a draft (POST, returns the draft, nothing saved); get the Profile; replace the Profile; propose a Profile Amendment (POST, returns the proposal with an id and a change list); confirm an Amendment by id.
- Applications: start (POST with the Job Posting text, returns the id immediately, then runs in the background); list; get one (state, Fit Report, current Drafts as Markdown, Violations, Feedback history, per-step usage and totals); post a decision (continue / approve / reject with Feedback / abandon); subscribe to events (SSE: Cover Letter text chunks plus progress and state-change events).
- Starting an Application before a Profile exists returns a client error.

### Storage and durability

- SQLite through Spring's `JdbcClient`, because storage is JSON documents with no relations for an ORM to map: Spring Data JDBC ships no SQLite dialect, and Hibernate's is community-maintained and untested in its CI (see `docs/research/orm-with-sqlite.md`). The Profile is stored as a single JSON text column. Applications have their own table with state, Job Posting, Fit Report, current Drafts, Violations, Feedback history and usage, with JSON columns for nested values.
- Agent run state uses the framework's checkpoint support with the file checkpoint store (`spring-ai-agent-checkpoint` artifact, to be added). On startup, Applications in a paused state can be resumed from their checkpoint by their run identification.
- The run identification of each Application's agent run is stored with the Application so that decisions can resume it.

### Models and configuration

- Anthropic via the existing Spring AI starter. Defaults: Sonnet 5.5 for extraction, Profile Amendment, fit analysis, tailoring and the Cover Letter; Haiku 5.5 for both judges. Each step's model is configurable in application configuration.
- The API key comes from the environment, never from committed configuration.

### Framework facts verified against 0.8.0

- Core jar provides `Agent<I,O>`, `ChatClientAgent`, `ModelGraphAgent`, `GraphAgent.builder(graph)`, `AgentNodes` (`subAgent`, `subgraph`, `parallel`, `interrupt`, `callModel`, `callModelStructured`), `SelectionPolicy.all()`, `ExecutionContextPropagation`, `RunIdentification`, `Feature`, and agent hooks, interceptors and listeners.
- `interrupt` takes an input type, a resume-answer type, and a function producing the payload shown to the human. Resume is through `resumeRun` / `resumeResult` with the run identification and the answer.
- Checkpointing and session memory are in separate artifacts: `spring-ai-agent-checkpoint` and `spring-ai-agent-session`. A `spring-ai-agent-test` artifact also exists and should be evaluated for faking the model in tests.
- Session memory is not required in v1: the Profile is a stored record, and Feedback history is kept on the Application.

## Testing Decisions

- **Good tests check external behaviour only**: what the API returns and what state an Application reaches, not which internal class was called or how a prompt is worded. Tests should survive refactoring of the graph's internals.
- **Primary seam: the HTTP API, with the model faked.** Tests run against the full application context through MockMvc. The only replaced collaborator is the model boundary: a scripted fake that returns prepared replies for each step (extraction, Amendment, fit, tailoring, Cover Letter, both judges). Each test uses a temporary SQLite file and a temporary checkpoint directory. Background Applications are observed by polling until the expected state is reached, with a timeout.
- Behaviours covered at the primary seam: onboarding (extract, edit, save, get); Amendment propose, confirm and ignore; starting an Application without a Profile; the Fit Report shape; the Weak gate (continue and abandon); Strong and Moderate skipping the gate; drafting producing both documents; the rendered Tailored CV carrying exact employers, titles and dates; each guardrail layer producing Violations; automatic retry stopping at 2; a reject with Feedback starting a new round; approve and abandon end states; invalid decisions rejected; several Applications in progress at once; an Application paused across a context restart resuming without repeating finished steps; usage recorded per step; SSE emitting Cover Letter chunks and progress events.
- **Secondary seam: pure functions tested directly.** The Tailored CV renderer and the guardrail's deterministic id checks have many edge cases (missing ids, current roles with no end date, empty sections), which are cheaper to cover without scripted model replies.
- **Live tests**: a handful of tests at the primary seam against the real model, tagged `live`, excluded by default, run only when explicitly requested with an API key present. They check that each agent's structured output parses and the full flow reaches the decision pause.
- **Prior art**: none beyond the generated context-load test. These tests establish the patterns.

## Out of Scope

- PDF (or any file) upload of the Base CV; input is plain text only.
- Any UI; the system is driven by REST, for example from IntelliJ HTTP client files.
- Fetching Job Postings from URLs.
- Exporting documents to PDF or DOCX.
- Languages other than English.
- Tracking what happens after approval (submission, interviews, offers, employer rejections).
- Multiple users, authentication and authorisation.
- A2A exposure or consumption.
- A SQLite-backed checkpoint store; the framework's file store is used.
- Session memory via `spring-ai-agent-session`.

## Further Notes

- Spring AI Agent 0.8.0 is an incubating project expected to merge into Spring AI 3.0. Expect API changes, and keep framework usage inside the Application graph and agent modules so that changes stay contained.
- Java 25 and Spring Boot 4.2 are already configured. Virtual threads should be enabled so that background Applications and parallel branches use the framework's preferred execution model.
- Likely stretch goals after v1: a SQLite checkpoint store, PDF input, a minimal HTML UI, exposing the fit-analysis agent over A2A.
