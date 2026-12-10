package com.course.registration;

import dev.langchain4j.model.openai.OpenAiChatModel;
import java.util.Locale;
import org.springframework.stereotype.Service;

@Service
public class CourseAssistant {
    private final Offering offering;

    public CourseAssistant(Offering offering) {
        this.offering = offering;
    }

    public String reply(String message) {
        if (message == null || message.isBlank()) return "Please provide a course-registration question or command.";

        String apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey != null && !apiKey.isBlank()) {
            String modelName = System.getenv().getOrDefault("OPENAI_MODEL", "gpt-4o-mini");
            String prompt = "You are a concise course registration assistant. "
                + "Current course: " + offering.courseId() + ", capacity: " + offering.capacity()
                + ", enrolled: " + offering.enrolledLearners()
                + ", waitlisted: " + offering.waitlistLearnerIds() + ". "
                + "Do not claim an operation was executed unless it is done by the API. "
                + "Answer this user request: " + message;
            try {
                return OpenAiChatModel.builder()
                    .apiKey(apiKey)
                    .modelName(modelName)
                    .build()
                    .chat(prompt);
            } catch (RuntimeException exception) {
                return "The AI provider could not answer: " + exception.getMessage();
            }
        }

        String lower = message.toLowerCase(Locale.ROOT);
        if (lower.contains("capacity") || lower.contains("status") || lower.contains("snapshot")) {
            return "Course " + offering.courseId() + " has capacity " + offering.capacity()
                + ", enrolled " + offering.enrolledLearners()
                + ", and waitlisted " + offering.waitlistLearnerIds() + ".";
        }
        if (lower.contains("enroll") || lower.contains("drop") || lower.contains("waitlist")) {
            return "Use POST /api/course/enroll or /api/course/drop. Example enrollment body: {\"learnerId\":\"learner-a\",\"hasPrerequisite\":true}";
        }
        return "No OpenAI API key is configured. The local assistant can report status or explain the enroll/drop endpoints.";
    }
}
