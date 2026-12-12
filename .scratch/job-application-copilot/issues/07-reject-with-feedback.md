# 07: Reject with Feedback

**What to build:** At the decision pause the candidate can reject the Drafts with free-text Feedback. Both Drafts are regenerated with the Feedback, as many times as the candidate likes. Each drafting round reads the current Profile, so adding a missing fact through a Profile Amendment and then rejecting brings that fact into the new Drafts.

**Blocked by:** 02 (Profile Amendments, plus keeping ids on edits), 06 (Cover Letter drafted in parallel)

**Status:** ready-for-agent

- [ ] Deciding *reject* with Feedback starts a new drafting round that regenerates both Drafts with the Feedback passed in
- [ ] *reject* without Feedback returns a client error
- [ ] There is no cap on reject rounds
- [ ] The Application keeps an ordered history of Feedback, visible when getting it
- [ ] Each drafting round uses the Profile as stored at the start of that round; the Fit Report is not recalculated
- [ ] A test confirms an Amendment, rejects, and sees the new fact available to the regenerated Drafts
