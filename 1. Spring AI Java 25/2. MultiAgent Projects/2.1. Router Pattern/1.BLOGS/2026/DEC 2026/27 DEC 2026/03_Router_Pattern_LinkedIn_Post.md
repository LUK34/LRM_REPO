**Learning in Public | Agentic AI Patterns with Java & Spring AI — Part 1**

How can an AI-powered application decide which specialist should handle a user's question?

I have been exploring the Router Pattern through a small customer-support prototype using Java, Spring Boot and Spring AI.

The architecture separates two responsibilities:

• AI-based classification — A triage component interprets the user's request and returns a structured category.
• Java-based routing — The application uses that category to select the appropriate specialist.

The prototype includes separate components for orders, returns and product enquiries, each with its own system instructions and relevant read-only tools.

One design choice I found particularly interesting is handling unsupported questions directly in Java, instead of invoking another specialist.

My key takeaway: the LLM can interpret natural language without being responsible for unrestricted application control. Java still defines the available routes and business capabilities.

This is a learning prototype, and my next focus is evaluating routing accuracy, handling ambiguous requests and exploring production-level safeguards.

I have documented the architecture, workflow and trade-offs in my first technical article.

Read the article: [INSERT PUBLISHED ARTICLE URL]

#Java #SpringBoot #SpringAI #AgenticAI #LearningInPublic
