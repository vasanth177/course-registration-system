package com.course.registration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CourseConfig {
    @Bean
    public Offering offering() {
        return new Offering("CS101", 2);
    }

    @Bean
    public CourseWaitlistAgent courseWaitlistAgent(Offering offering) {
        return new CourseWaitlistAgent(offering);
    }
}
