# 05: Tailored CV drafting and the decision pause

**What to build:** After the gate, the tailoring agent produces a Tailored CV plan: which roles, Achievements, skills and projects to include, by Profile id, with reworded Achievement text. Code renders the plan to Markdown, copying employers, titles and dates from the Profile (ADR-0002). The Application then pauses for the candidate's decision: *approve* ends it as Approved, *abandon* ends it as Abandoned.

**Blocked by:** 04 (Weak Verdict gate with a decision endpoint)

**Status:** ready-for-agent

- [ ] The tailoring agent is a typed node that outputs a Tailored CV plan referencing Profile ids
- [ ] The rendered Tailored CV Markdown shows employers, titles and dates exactly as in the Profile, whatever the model returned
- [ ] The rendered Tailored CV can include Profile facts that weren't on the Base CV
- [ ] The Application moves through Drafting to AwaitingDecision, and getting it shows the Tailored CV Markdown
- [ ] *approve* moves it to Approved and *abandon* to Abandoned; both end states stay viewable
- [ ] Direct tests cover the renderer's edge cases: a current role with no end date, empty sections, plan ordering
- [ ] The tailoring step's model is configurable (default Sonnet 5.5)
