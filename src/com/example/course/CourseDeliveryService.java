package com.example.course;

import java.io.IOException;
import java.time.Instant;

public final class CourseDeliveryService {
    private final InfraiClient client;

    public CourseDeliveryService(InfraiClient client) { this.client = client; }

    public String deliverDeadline(String to, String course, Instant deadline, Instant now) throws IOException, InterruptedException {
        if (!deadline.isAfter(now)) return "deadline_passed";
        String body = "{\"to\":\"" + to + "\",\"subject\":\"Deadline reminder: " + course + "\",\"body\":\"Your " + course + " deadline is " + deadline + ".\"}";
        return InfraiClient.value(client.request("POST", "/v1/email/send", body, true), "message_id");
    }
}
