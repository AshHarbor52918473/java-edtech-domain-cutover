package com.example.course;

import java.time.Instant;

public final class CourseDeadlineTest {
    public static void main(String[] args) throws Exception {
        CourseDeliveryService service = new CourseDeliveryService(null);
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        String result = service.deliverDeadline("learner@example.edu", "Biology", now, now);
        if (!result.equals("deadline_passed")) throw new AssertionError(result);
        System.out.println("deadline decision: passed deadlines are not sent");
    }
}
