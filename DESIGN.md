# Course Offering Registration — Design

## Boundary

`Offering` owns course capacity, enrolled learners, and the FIFO waitlist for one course offering. `CourseWaitlistAgent` is a deterministic command executor around `Offering`. Spring Boot exposes HTTP operations; `CourseAssistant` optionally uses LangChain4j's OpenAI `ChatModel` for explanations, while registration mutations occur only through validated HTTP endpoints and `Offering`.

## Data and API

- Immutable `courseId` and `capacity`.
- `enrolled`: ordered set, unique learner IDs, maximum `capacity`.
- `waitlist`: insertion-ordered entries containing learner ID and the eligibility snapshot supplied at waitlist time.
- `waitlistedLearners`: set that prevents duplicate waiting records.
- Public operations: `enroll(learnerId, hasPrerequisite)` and `drop(learnerId)`.

## Policy

- With available capacity, eligibility is required; otherwise return `NOT_ELIGIBLE`.
- When full, eligible and ineligible learners may join once.
- Duplicate enrollment and waitlist attempts return explicit statuses.
- Drop succeeds only for an enrolled learner.
- Promotion skips ineligible entries in place and promotes eligible entries FIFO until capacity is full or no eligible entries remain.

## Invariants

- Enrolled size never exceeds capacity.
- A learner never appears in both enrollment and waitlist collections.
- Duplicate learner IDs are prevented in each collection.
- Waitlist insertion order is preserved.

## Concurrency and persistence

Both `Offering` and `CourseWaitlistAgent` synchronize mutations. `Offering` owns synchronized state operations, so direct calls and agent calls remain serialized. State is local to one JVM and is not durable. Production persistence and cross-instance locking would require separate storage and coordination layers.

## Tradeoffs

The implementation deliberately excludes HTTP, identity, prerequisite catalog, database, and multi-course infrastructure. Eligibility is passed explicitly to keep the exercise bounded and testable.
