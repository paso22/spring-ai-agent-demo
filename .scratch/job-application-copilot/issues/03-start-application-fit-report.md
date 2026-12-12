# 03: Start an Application and get its Fit Report

**What to build:** The candidate submits a Job Posting, which starts an Application. The id comes back immediately and the work runs in the background. A Spring AI Agent graph runs fit analysis against the current Profile and stores a typed Fit Report. The candidate can list Applications and open one to see its state and Fit Report. For now the graph ends after fit analysis; later tickets extend it.

**Blocked by:** 01 (Profile onboarding)

**Status:** ready-for-agent

- [ ] Starting an Application returns its id immediately, and the Application begins in the Analyzing state
- [ ] Starting an Application before a Profile exists returns a client error
- [ ] Once analysis completes, the Application shows a Fit Report: Requirements, each Met/Partial/Missing with evidence Profile ids, a Verdict of Strong/Moderate/Weak, and a rationale (no numeric score)
- [ ] The Application flow is built as a typed Spring AI Agent graph with the fit-analysis agent as a typed node
- [ ] Applications are stored in their own SQLite table; listing returns all Applications with their state; getting an unknown id returns not found
- [ ] Several Applications can be in progress at once without interfering with each other
- [ ] Background execution uses virtual threads
- [ ] HTTP-level tests observe background completion by polling with a timeout; the fit step's model is configurable (default Sonnet 5.5)
