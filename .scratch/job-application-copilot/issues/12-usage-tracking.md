# 12: Usage tracking

**What to build:** Every Application records how long each step took and how many tokens it used, via an agent listener. Getting an Application shows the per-step figures and totals, so the candidate can see what each Application costs and which step is slow.

**Blocked by:** 03 (Start an Application and get its Fit Report)

**Status:** ready-for-agent

- [ ] A listener records, per model step, the duration and the input and output tokens against the Application
- [ ] Getting an Application shows per-step usage and total tokens
- [ ] Usage accumulates across steps added by later tickets without changes to the listener
- [ ] Usage is stored with the Application and survives a restart
- [ ] An HTTP-level test with the fake model reporting token counts sees them reflected
