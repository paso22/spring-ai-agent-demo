# 09: Guardrail judge layers

**What to build:** The guardrail gains its two model-based layers. An Achievement faithfulness judge checks that each reworded Achievement claims nothing beyond its original. A Cover Letter judge checks the Cover Letter's claims against the Profile, including that it never claims a Requirement the Fit Report marked Missing. Their Violations feed the same retry loop.

**Blocked by:** 08 (Guardrail, deterministic layer, plus the retry loop)

**Status:** ready-for-agent

- [ ] Each reworded Achievement is judged against its source Achievement; an added claim (for example, "led a team") produces a Violation
- [ ] The Cover Letter judge produces Violations for claims the Profile doesn't support
- [ ] The Cover Letter claiming a Missing Requirement produces a Violation; mentioning it as an area to grow does not
- [ ] The layers run in order (deterministic, Achievement judge, Cover Letter judge), and all their Violations go into the same retry loop
- [ ] Both judge steps' models are configurable (default Haiku 5.5)
- [ ] A `live` test checks a deliberately inflated Achievement is flagged by the real judge
