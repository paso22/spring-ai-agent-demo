# 11: Live event stream

**What to build:** The candidate can subscribe to an Application's live event stream over Server-Sent Events. It carries the Cover Letter text as it's generated, plus progress and state-change events such as "Fit Report ready", "Drafts ready" and "awaiting decision".

**Blocked by:** 06 (Cover Letter drafted in parallel)

**Status:** ready-for-agent

- [ ] An SSE endpoint per Application emits Cover Letter text chunks while it's generated
- [ ] State changes and progress milestones are emitted as typed events on the same stream
- [ ] Subscribing to an unknown Application returns not found
- [ ] The stream completes when the Application reaches a pause or an end state
- [ ] Streaming uses the framework's `Source` model (no Reactor needed in application code)
- [ ] An HTTP-level test receives chunks and a final state event using the scripted fake model
