# AI-Assisted Engineering Record

## Purpose

AI was used as an engineering assistant for implementation, review, debugging, documentation, and framework integration. All AI-generated suggestions were independently reviewed, modified where necessary, and verified through source review, JUnit tests, MockMvc tests, and live HTTP checks.

No credentials or API keys were included in prompts or recorded output.

## Step-by-Step Progress

### Step 1 — Define the bounded implementation

**Prompt sent:**

> Implement a bounded Java course-registration slice for one offering. Include enrollment, dropping, FIFO waitlist promotion, prerequisite assumptions, focused JUnit tests, and a proportionate design specification.

**AI response summary:**

- Proposed an in-memory `Offering` service.
- Used synchronized methods to serialize state changes.
- Used an ordered set for enrolled learners.
- Used an ordered waitlist and duplicate-check set.
- Suggested JUnit coverage for capacity, duplicate requests, promotion, and prerequisites.

**Review outcome:**

- **Accepted:** The bounded service boundary, in-memory state, and synchronized mutation approach.
- **Edited:** Clarified that ineligible learners are rejected while seats remain but may remain on the waitlist once the course is full.
- **Verified independently:** Reviewed `Offering.enroll()` and `Offering.drop()` and tested capacity, duplicate, prerequisite, and waitlist invariants.

**Files informed:**

- `app/src/main/java/com/course/registration/Offering.java`
- `app/src/test/java/com/course/registration/OfferingTest.java`
- `DESIGN.md`

### Step 2 — Diagnose and refine waitlist eligibility

**Prompt sent:**

> Diagnose the ineligible-waitlist behavior. Determine whether the policy or the test is wrong, and apply one policy consistently. An ineligible learner must not be enrolled or promoted.

**AI response summary:**

- Identified that ineligible full-course learners were initially being rejected instead of being retained according to the intended policy.
- Recommended retaining them in the queue and skipping them during promotion.

**Review outcome:**

- **Accepted:** Retain ineligible full-course waitlist entries.
- **Accepted:** Skip ineligible entries while preserving their queue position.
- **Rejected:** The alternative of removing ineligible entries, because the documented requirement allows the project to retain and skip them consistently.
- **Verified independently:** Added a test where an ineligible B precedes eligible C, confirming that dropping A promotes C and leaves B waiting.

**Files informed:**

- `Offering.java`
- `OfferingTest.java`
- `DESIGN.md`
- `README.md`

### Step 3 — Add a deterministic command agent

**Prompt sent:**

> Add a thin autonomous agent around the synchronized offering service. It should accept typed enrollment and drop commands, produce clear results, record execution history, and expose a state snapshot.

**AI response summary:**

- Proposed sealed `AgentCommand` types named `Enroll` and `Drop`.
- Proposed immutable result, execution, and snapshot records.
- Suggested synchronized agent-facing operations.

**Review outcome:**

- **Accepted:** The typed command interface and immutable response records.
- **Edited:** Kept all state mutations inside `Offering`; the agent only translates commands into service calls and records results.
- **Rejected:** Any external LLM or probabilistic decision-making for enrollment mutations. Deterministic registration behavior is safer and more auditable.
- **Verified independently:** Added tests for command statuses, promotion, execution history, repeated drops, and immutable snapshots.

**Files informed:**

- `app/src/main/java/com/course/registration/CourseWaitlistAgent.java`
- `app/src/main/java/com/course/registration/AgentExecution.java`
- `app/src/test/java/com/course/registration/CourseWaitlistAgentTest.java`

### Step 4 — Resolve build and environment issues

**Prompt sent:**

> Diagnose the Gradle/JDK setup, minimize build dependencies, and identify a build path that works in this environment.

**AI response summary:**

- Recommended JDK 21.
- Recommended Maven Central for JUnit dependencies.
- Suggested using an installed Gradle distribution if Gradle wrapper download fails due to certificate trust.

**Review outcome:**

- **Accepted:** JDK 21 and Maven Central dependencies.
- **Edited:** Used Gradle 9.1.0 already available in the environment rather than changing project infrastructure.
- **Rejected:** An optional Foojay/toolchain resolver because it was unnecessary and could introduce another dependency-resolution failure.
- **Verified independently:** Compiled and ran the complete Gradle test suite under JDK 21.

**Files informed:**

- `app/build.gradle`
- `settings.gradle`
- `gradle.properties`
- `README.md`

### Step 5 — Add Spring Boot and LangChain4j integration

**Prompt sent:**

> Build the project using Java, Spring Boot, and LangChain4j while preserving the bounded course-registration rules. Add REST endpoints and optional OpenAI chat support.

**AI response summary:**

- Proposed Spring Boot HTTP controllers and beans.
- Proposed LangChain4j's OpenAI model for chat assistance.
- Proposed a local fallback for environments without an API key.
- Suggested MockMvc testing for the HTTP layer.

**Review outcome:**

- **Accepted:** Spring Boot REST endpoints, LangChain4j integration, and MockMvc coverage.
- **Edited:** Split deterministic registration operations from conversational assistance. Chat may explain state but cannot change course enrollment state.
- **Edited:** Created an API-key-free deterministic fallback so the application starts and chat remains usable without credentials.
- **Rejected:** LLM-triggered registration mutations, because they would introduce non-deterministic state changes.
- **Verified independently:** Added controller tests, ran the complete suite, started the server, and made live HTTP calls.

**Files informed:**

- `app/build.gradle`
- `app/src/main/java/com/course/registration/App.java`
- `app/src/main/java/com/course/registration/CourseConfig.java`
- `app/src/main/java/com/course/registration/CourseController.java`
- `app/src/main/java/com/course/registration/CourseAssistant.java`
- `app/src/test/java/com/course/registration/CourseControllerTest.java`
- `README.md`

### Step 6 — Final code and evidence review

**Prompt sent:**

> Review the implementation and tests for requirement coverage, undocumented assumptions, security risks, and a clear submission narrative.

**AI response summary:**

- Suggested documenting eligibility assumptions, state limitations, run commands, and verification evidence.
- Identified the need to avoid publishing secrets in documentation or prompts.

**Review outcome:**

- **Accepted:** Requirement-focused documentation and limitation statements.
- **Accepted:** Environment-variable-based API-key configuration.
- **Edited:** Added explicit statements that state is process-local and that no database, identity, catalog, or distributed locking is included.
- **Verified independently:** Reviewed source, test reports, and live API responses.

**Files informed:**

- `README.md`
- `DESIGN.md`
- `AI_USE_RECORD.md`

## Verification Evidence

| Check | Evidence |
|---|---|
| Java compilation | Gradle compiled the complete application successfully under JDK 21. |
| Automated tests | 14 JUnit/MockMvc tests passed. |
| Capacity and promotion | Tests and live calls confirmed capacity, FIFO promotion, and ineligible-entry skipping. |
| Duplicate requests | Live and unit tests confirmed duplicate enrollment/waitlist behavior. |
| Invalid and repeated drops | Tests confirmed `NOT_ENROLLED` without state corruption. |
| Concurrent enrollment | A focused test submitted 20 concurrent requests against capacity 2 and verified enrollment size remained 2. |
| REST service | Spring Boot started on port 8080 and health, enrollment, snapshot, and chat endpoints responded successfully. |
| Live waitlist scenario | The live API promoted eligible learner C after learner A dropped and retained ineligible learner D on the waitlist. |
| AI fallback | `/api/course/chat` worked without an OpenAI API key and did not mutate registration state. |

## Candidate Responsibility Summary

The candidate reviewed AI output rather than relying on it automatically. AI-assisted implementation covered initial design, eligibility diagnosis, test structure, build troubleshooting, Spring integration, and documentation. The candidate independently accepted, edited, or rejected suggestions, reviewed source behavior, and verified the final implementation using unit tests, HTTP tests, and live endpoint checks.
