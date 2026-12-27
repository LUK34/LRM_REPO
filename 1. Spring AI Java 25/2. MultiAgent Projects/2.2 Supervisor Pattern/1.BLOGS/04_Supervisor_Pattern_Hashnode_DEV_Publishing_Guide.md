# Publishing guide — Supervisor Pattern (Part 02)

Publication: Engineering with Luke
Series: Agentic AI Design Patterns with Java & Spring AI

## Shared article information

**Title:** Agentic AI Design Patterns with Java & Spring AI — Part 2: The Supervisor Pattern

**Subtitle:** Coordinating specialized AI agents through Spring AI tool calling and consolidating multi-intent responses using Java.

**Suggested slug:** agentic-ai-supervisor-pattern-java-spring-ai

**SEO title:** Supervisor Pattern with Java and Spring AI

**SEO description:** Learn how a supervisor delegates tasks to specialist AI agents using Spring AI tool calling, combines their findings and supports multi-intent requests.

**Tags:** Java, Spring Boot, Spring AI, Agentic AI, Generative AI. Select the closest available tags within each platform's allowed tag count.

## Hashnode — publish this first

1. Open Engineering with Luke and click Write.
2. Paste the title and subtitle in the separate fields.
3. Upload 03_Supervisor_Pattern_Hashnode_Cover.jpg as the cover.
4. Open 01_Supervisor_Pattern_Spring_AI_Blog.md and copy the contents, excluding the first H1 title if the editor already displays it.
5. Under Technology stack and architecture, replace the local image reference by uploading 02_Supervisor_Pattern_Architecture.png into the article body.
6. Preview headings, tables, code blocks, diagram and references.
7. Add the article to the same series as Part 1 if the series feature is available; link Part 1 using its actual published URL.
8. Add SEO details and tags if the editor offers those settings.
9. Publish after reviewing the facts and wording. Save the public article URL.

## DEV Community — cross-publish

1. Create a new post and use the same title and JPEG cover.
2. Paste the same Markdown (excluding the duplicate H1).
3. Remove the local image reference and use the image upload icon or drag the PNG into the editor under Technology stack and architecture.
4. Use the platform-generated image URL; never use a local file path.
5. Add the closest available tags, e.g. java, springboot, ai, architecture, within the editor's tag limit.
6. In Advanced Options, set the canonical URL to the original published Hashnode article URL, if available.
7. Link Part 1 using its actual public URL.
8. Preview and publish. Confirm that every link and image works.

## Suggested local tests (private checklist)

Endpoint: GET /api/supervisor/ask, query parameter: message. Use the local base URL and context path for your actual deployment.

| Message | Expected behavior |
|---|---|
| Where is my order O-1001? | Request Orders; synthetic order is shipped |
| Is the Coffee Maker in stock? | Request Products; fixture contains stock |
| Can I return order O-1002, and is the Yoga Mat in stock? | Request Returns and Products; combine answers based on delivery date/policy and stock |
| Can I return order O-1003? | Request Returns; evaluate the older delivery against the example policy |
| Who won yesterday's football match? | Unsupported-topic response as instructed by the supervisor prompt |
| What is the status of order NONEXISTENT? | No matching order; no invention |

These are expected outcomes inferred from code and synthetic fixtures, not verified model or API responses. Dates in the fixture are relative to application startup; freshly restart before testing time-sensitive eligibility. Do not publish private logs or real customer details. Test multiple runs to see whether specialists are consistently selected.

## Before publishing

- [ ] Verify all claims and be able to explain each step independently.
- [ ] Run the endpoint locally and save genuine, sanitized examples if desired.
- [ ] Do not present inferred behavior or expected outcomes as successful tests.
- [ ] Use only code/material you have rights to share; preserve required attribution.
- [ ] Replace relative image reference with a platform-hosted image.
- [ ] Link your previous Router Pattern article.
- [ ] Review AI-content disclosure options on both platforms and choose accurately.
- [ ] Check canonical URL on DEV points to the original Hashnode article.

## Alt text

Cover: Engineering with Luke, Agentic AI Design Patterns Part 02 — The Supervisor Pattern. Java, Spring Boot and Spring AI, with one supervisor connected to three specialists.

Architecture: A user message enters the REST controller and supervisor. SupervisorTools delegates requests to orders, returns and products specialists. The specialists call read-only order or product lookups and return their answers to the supervisor, which generates one combined response.

## Review notes

The supplied Supervisor Pattern archive was inspected. The public blog describes the actual classes and source-level workflow without reproducing course code. The POM declares Java 25, Spring Boot 4.1.3 and Spring AI 2.1.1; runtime compatibility and behavior are not independently verified. No OpenAI call or project build has been performed. The included test is a context-load test only. Course-derived source publication rights are not established, so do not upload the full project without determining permissions. No posts have been published automatically.
