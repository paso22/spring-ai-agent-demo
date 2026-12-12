# 04: Weak Verdict gate with a decision endpoint

**What to build:** When the Fit Report's Verdict is Weak, the Application pauses and asks the candidate whether to continue. The candidate answers through a decision endpoint, which resumes the paused run. Strong and Moderate Verdicts pass straight through. This introduces the interrupt, resume and decision pattern that the later approval pause reuses, backed by the framework's in-memory checkpoint store.

**Blocked by:** 03 (Start an Application and get its Fit Report)

**Status:** ready-for-agent

- [ ] A Weak Verdict moves the Application to AwaitingWeakFitDecision via a graph interrupt behind a conditional edge
- [ ] Deciding *continue* resumes the run past the gate (until drafting exists, the run then ends)
- [ ] Deciding *abandon* moves the Application to Abandoned
- [ ] Strong and Moderate Verdicts never pause at the gate
- [ ] The run identification is stored with the Application and used to resume it
- [ ] A decision that doesn't fit the current state (for example, *continue* while Analyzing) returns a client error and changes nothing
