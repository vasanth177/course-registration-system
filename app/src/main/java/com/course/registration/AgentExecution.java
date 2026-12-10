package com.course.registration;

import java.time.Instant;
import java.util.List;

public record AgentExecution(
    String commandType,
    String learnerId,
    String status,
    List<String> promoted,
    Instant timestamp,
    String outcome
) {}
