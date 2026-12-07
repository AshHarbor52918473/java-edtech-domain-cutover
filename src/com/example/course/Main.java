package com.example.course;

import java.time.Instant;

public final class Main {
    public static void main(String[] args) throws Exception {
        if (args.length != 2) throw new IllegalArgumentException("usage: Main <domain> <learner-email>");
        InfraiClient client = new InfraiClient();
        String status = new DomainOnboardingService(client).onboard(args[0]);
        String messageId = new CourseDeliveryService(client).deliverDeadline(args[1], "Algebra 101", Instant.now().plusSeconds(86400), Instant.now());
        System.out.println("verification.status=" + status);
        System.out.println("message_id=" + messageId);
    }
}
