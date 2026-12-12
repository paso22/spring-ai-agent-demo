# 02: Profile Amendments, plus keeping ids on edits

**What to build:** The candidate describes a change to their Profile in plain words (a Profile Amendment). An agent returns a proposed Profile plus a short human-readable list of changes, and nothing changes until the candidate confirms it. Replacing the Profile by hand keeps existing item ids and assigns ids only to new items, so past Applications keep pointing at the right facts.

**Blocked by:** 01 (Profile onboarding)

**Status:** ready-for-agent

- [ ] Proposing a Profile Amendment returns an Amendment id, the proposed Profile and a list of changes, and the stored Profile is unchanged
- [ ] Confirming the Amendment by id makes the proposed Profile the stored Profile
- [ ] An Amendment that is never confirmed has no effect; confirming an unknown Amendment returns a not-found error
- [ ] Proposing an Amendment before a Profile exists returns a client error
- [ ] On replace or confirm, items that keep their id keep it; items without an id get a new unique id
- [ ] The Amendment step's model is configurable (default Sonnet 5.5)
