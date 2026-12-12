# 06: Cover Letter drafted in parallel

**What to build:** The Cover Letter is drafted at the same time as the Tailored CV, in a parallel node that waits for both branches. Both Drafts then appear on the Application at the decision pause.

**Blocked by:** 05 (Tailored CV drafting and the decision pause)

**Status:** ready-for-agent

- [ ] Tailoring and the Cover Letter run as branches of a `parallel` node with the all-branches selection policy
- [ ] Each branch receives only the Profile, the Job Posting and the Fit Report
- [ ] The Cover Letter is Markdown of about 250–400 words, addressed to the posting's employer, and may mention Partial or Missing Requirements as areas to grow
- [ ] At AwaitingDecision, getting the Application shows both Drafts
- [ ] The Cover Letter step's model is configurable (default Sonnet 5.5)
