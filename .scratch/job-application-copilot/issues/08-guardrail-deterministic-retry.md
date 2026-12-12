# 08: Guardrail, deterministic layer, plus the retry loop

**What to build:** After drafting, a guardrail checks the Drafts for Violations. This ticket adds the first, deterministic layer: every id the Tailored CV plan references must exist in the Profile used for that round. When Violations are found, the Drafts are regenerated with the Violations passed in as corrections, up to 2 automatic retries. If Violations remain after that, the Application pauses for the decision with them shown.

**Blocked by:** 06 (Cover Letter drafted in parallel)

**Status:** ready-for-agent

- [ ] A plan referencing a role, Achievement, skill or project id that doesn't exist produces a Violation stating the claim, the reason and the id
- [ ] The Application passes through a Checking state after drafting
- [ ] Violations trigger regeneration of both Drafts with the Violations passed as corrections, at most 2 times per drafting round
- [ ] Drafts that pass go straight to AwaitingDecision with no Violations
- [ ] After 2 failed retries, the Application reaches AwaitingDecision with the remaining Violations shown, and the candidate can still approve, reject or abandon
- [ ] A reject with Feedback starts a new drafting round with the retry counter reset
- [ ] Direct tests cover the id checks' edge cases
