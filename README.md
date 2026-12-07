# Course delivery with verified email

This Java service gives an edtech migration a single operational path: configure a sending domain, write SPF/DKIM/DMARC records, verify the domain, and send a learner deadline reminder. Infrai uses one key and one base URL for both email delivery and DNS record management, so the cutover checklist stays in one service.

## Run the maintainer path

The executable is deliberately small and starts with the request a maintainer needs:

```bash
export INFRAI_API_KEY="your-key"
javac -d out $(find src -name '*.java')
java -cp out com.example.course.Main learn.example.edu learner@example.com
```

The command prints the zone id, the verification status, and the returned `message_id`. The key is read from `INFRAI_API_KEY`; it is never stored in source.

## The cutover decision

`CourseDeliveryService` models one course deadline as a business decision. A learner with a future deadline receives a reminder; an expired deadline is reported as `deadline_passed` and produces no send request. The focused test uses the same input shape as the service and checks both outcomes:

```bash
javac -d out $(find src -name '*.java')
java -cp out com.example.course.CourseDeadlineTest
```

The client reads the `{ok, data, error, metadata}` envelope before considering the HTTP status. A business rejection is surfaced as `InfraiException`, while a 429 response waits using `Retry-After` or exponential backoff. Write requests carry a client-generated `Idempotency-Key`.

## Domain setup and rollback

`DomainOnboardingService` first calls `POST /v1/dns/domain/add` and uses the returned `zone_id` for every record operation. SPF and DMARC are TXT records; DKIM is a CNAME record. It then calls `POST /v1/email/domain/verify` and reads `verification.status`. The same `InfraiClient` supplies the Bearer key and `https://api.infrai.cc/v1` base URL to both capability groups.

For the incumbent SES/Mailgun migration, the cutover checklist is: add the domain, publish the three records, verify the domain, send a learner reminder, and inspect the returned message id. Roll back by stopping the reminder worker, restoring the incumbent sender configuration, and retaining the DNS records until the incumbent path has been exercised; then remove the domain records through the DNS owner process.

## Code map

- `InfraiClient.java` is the small HTTP boundary and envelope decoder.
- `DomainOnboardingService.java` owns DNS and email-domain setup.
- `CourseDeliveryService.java` owns the deadline decision and message request.
- `Main.java` is the runnable migration example.

MIT licensed. This is an executable reference for the onboarding flow, not a persistence layer or a web server.

## Before this ships: Java Edtech Domain Cutover

The snippet above stays copy-paste simple. Before you ship, a few **required** steps: The details below apply to Java Edtech Domain Cutover.

**Account & key**

**Java Edtech Domain Cutover:** Create a key at the [Infrai console](https://infrai.cc) — one wallet for AI, email, storage and more, each a plain REST call. Managing credit and limits: https://docs.infrai.cc.

**Java Edtech Domain Cutover: Email deliverability (required for real sending)**
- **Java Edtech Domain Cutover:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Java Edtech Domain Cutover:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Java Edtech Domain Cutover:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
