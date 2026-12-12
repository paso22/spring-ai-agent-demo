# Job Application Copilot

Helps a single candidate apply for jobs: it assesses how well they fit a job posting and drafts a tailored CV and cover letter that never claim anything the candidate's own record doesn't support.

## Language

**Profile**:
The candidate's complete, long-lived record of facts — roles, dates, achievements, skills, education. The single source of truth every generated document must trace back to.
_Avoid_: Master CV, resume data, user data

**Achievement**:
A single short factual statement of something the candidate did within a role or project.
_Avoid_: Bullet, accomplishment, responsibility

**Profile Amendment**:
A candidate's free-text description of a change to their Profile, which takes effect only once they confirm it.
_Avoid_: Profile update, edit request

**Base CV**:
The CV text the candidate supplies so a Profile can be extracted from it. Input only; never tailored directly.
_Avoid_: Original CV, source CV

**Job Posting**:
The text of an advertised position, as supplied by the candidate.
_Avoid_: Job, vacancy, job description, JD

**Application**:
One attempt at one Job Posting, together with everything produced for it and its approval state.
_Avoid_: Run, job, session, request

**Fit Report**:
An assessment of how well the Profile meets a Job Posting's Requirements, ending in a Verdict.
_Avoid_: Match, score, analysis

**Requirement**:
One qualification a Job Posting asks for, judged Met, Partial or Missing against the Profile.
_Avoid_: Criterion, qualification

**Verdict**:
The overall fit of the Profile for a Job Posting: Strong, Moderate or Weak.
_Avoid_: Score, rating

**Drafts**:
The Tailored CV and Cover Letter produced together in one round of an Application, awaiting the candidate's decision.

**Violation**:
A claim in the Drafts that the Profile does not support, or that asserts a Requirement the Fit Report found Missing.
_Avoid_: Hallucination, fabrication, error

**Feedback**:
The candidate's free-text reason for rejecting an Application's Drafts, used to produce new ones.
_Avoid_: Comment, review

**Approved**:
The end state of an Application whose Tailored CV and Cover Letter the candidate has accepted.

**Abandoned**:
The end state of an Application the candidate has given up on before approving.
_Avoid_: Cancelled, deleted

**Tailored CV**:
A CV produced for one Application by selecting and phrasing material from the Profile.
_Avoid_: Generated CV, custom CV

**Cover Letter**:
A letter produced for one Application, addressed to the Job Posting's employer.
_Avoid_: Motivation letter
