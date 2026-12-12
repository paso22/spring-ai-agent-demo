# 10: Pauses survive a restart

**What to build:** Paused Applications survive the system being restarted. Agent run state is stored with the framework's file checkpoint store, and after a restart a decision on a paused Application resumes it exactly where it stopped, without repeating finished steps.

**Blocked by:** 04 (Weak Verdict gate with a decision endpoint)

**Status:** ready-for-agent

- [ ] The `spring-ai-agent-checkpoint` dependency is added and the file checkpoint store replaces the in-memory store
- [ ] The checkpoint directory is configurable; tests use a temporary directory
- [ ] An Application paused at a gate, with the application context restarted, accepts a decision and continues correctly
- [ ] Steps finished before the pause are not run again after resume (verified by the fake model receiving no repeat calls)
