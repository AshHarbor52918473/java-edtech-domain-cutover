package com.example.course;

import java.io.IOException;

public final class DomainOnboardingService {
    private final InfraiClient client;

    public DomainOnboardingService(InfraiClient client) { this.client = client; }

    public String onboard(String domain) throws IOException, InterruptedException {
        String domainReply = client.request("POST", "/dns/domain/add", "{\"domain\":\"" + domain + "\"}", true);
        String zoneId = InfraiClient.value(domainReply, "zone_id");
        record(zoneId, "TXT", domain, "v=spf1 include:spf.infrai.cc ~all");
        record(zoneId, "TXT", "_dmarc." + domain, "v=DMARC1; p=none; rua=mailto:dmarc@" + domain);
        record(zoneId, "CNAME", "mail._domainkey." + domain, "dkim.infrai.cc");
        String verification = client.request("POST", "/email/domain/verify", "{\"domain\":\"" + domain + "\"}", true);
        return InfraiClient.value(verification, "status");
    }

    private void record(String zoneId, String type, String name, String content) throws IOException, InterruptedException {
        String body = "{\"zone_id\":\"" + zoneId + "\",\"record_type\":\"" + type + "\",\"name\":\"" + name + "\",\"content\":\"" + content + "\"}";
        client.request("PUT", "/v1/dns/record/upsert", body, true);
    }
}
