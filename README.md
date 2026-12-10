# Course Waitlist (Java/Spring Boot/LangChain4j)

A bounded in-memory course-registration service for one course offering. It provides a Spring Boot HTTP API, LangChain4j/OpenAI chat assistance, synchronized enrollment, dropping, FIFO waitlist promotion, typed agent commands, and JUnit tests.

## Assumptions

- `hasPrerequisite=true` means eligible; `false` means ineligible.
- If capacity is available, an ineligible learner is rejected and is not waitlisted.
- If the course is full, eligible and ineligible learners may join the waitlist once.
- Ineligible waitlist entries remain queued and are skipped during promotion. Their eligibility snapshot is not rechecked.
- Promotion removes and enrolls eligible entries in insertion order until capacity is full or the queue is exhausted.
- State is process-local and resets when the JVM restarts.

## Run

Requires JDK 21+ and Gradle 8.14+ or 9.x.

Set JDK 21 explicitly, for example:

```powershell
$env:JAVA_HOME="C:\Users\919796\AppData\Local\Temp\1\jdk21\jdk-21.0.13.1+2"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

Using an installed Gradle:

```powershell
& "$env:USERPROFILE\.gradle\wrapper\dists\gradle-9.1.0-bin\9agqghryom9wkf8r80qlhnts3\gradle-9.1.0\bin\gradle.bat" test
& "$env:USERPROFILE\.gradle\wrapper\dists\gradle-9.1.0-bin\9agqghryom9wkf8r80qlhnts3\gradle-9.1.0\bin\gradle.bat" bootRun
```

The service listens on `http://localhost:8080`.

```powershell
Invoke-RestMethod http://localhost:8080/api/course/health
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/course/enroll -ContentType application/json -Body '{"learnerId":"learner-a","hasPrerequisite":true}'
Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/course/chat -ContentType application/json -Body '{"message":"What is the capacity status?"}'
```

Optional LangChain4j/OpenAI chat support:

```powershell
$env:OPENAI_API_KEY="your-key"
$env:OPENAI_MODEL="gpt-4o-mini"
```

Without a key, `/api/course/chat` uses a local deterministic fallback and never creates a registration side effect.

## Deliverables

- `DESIGN.md`: service boundary, invariants, policy, concurrency, and tradeoffs.
- `AI_USE_RECORD.md`: prompts, decisions, and verification evidence.
- `app/src/main/java/com/course/registration/`: implementation.
- `app/src/test/java/com/course/registration/`: focused JUnit tests.

## Limitations

No HTTP API, database, authentication, prerequisite catalog, multi-course support, or distributed locking is included. Cross-process persistence and multi-instance coordination are follow-up work.
