# Agentic AI Design Patterns with Java & Spring AI — Part 2: The Supervisor Pattern

*The router selects a specialist. The supervisor coordinates specialists to answer the customer's request.*

In Part 1 of this learning-in-public series, I explored the Router Pattern, where an LLM classifies a request and Java selects a specialist using a predefined routing decision.

For Part 2, I have been exploring a customer-support prototype based on the Supervisor Pattern. The question this time is: what happens when a single customer message requires help from several specialized AI components?

## 1. Understanding the Supervisor Pattern

A supervisor acts as a coordinator responsible for understanding a request, consulting one or more specialists and constructing a response from their results.

Imagine a support team in an online shop. One specialist handles shipping questions, another handles return policies, and a third handles product information. A customer might ask about delivery status, return eligibility and product availability in the same message.

Instead of selecting just one department, the supervisor can delegate the individual questions to the relevant specialists and combine their answers.

This is centralized, model-driven delegation. It does not require the specialists to communicate directly with one another, and it does not imply that they run in parallel.

## 2. From Router to Supervisor

In the Router Pattern prototype from Part 1, the model returns a category and the Java controller uses a switch expression to dispatch the request to one specialist. An unsupported category is handled directly in Java.

The Supervisor Pattern prototype takes a different approach: the coordinator receives the customer message and can request specialist calls through Spring AI tool calling. Specialists return their findings to the supervisor, which produces the final answer.

| Aspect | Router prototype | Supervisor prototype |
|---|---|---|
| Decision | Model classifies into an enum | Model selects specialist tools |
| Orchestration | Java switch expression | Spring AI tool calling |
| Specialists | One selected branch | One or more, as needed |
| Output | Category, reason and answer | Combined text response |
| Unsupported questions | Fixed Java fallback | Supervisor prompt instructs a fallback |
| Trade-off | Simpler, predictable dispatch | More flexible, with additional call overhead and less predictable selection |

These differences describe my two learning prototypes rather than universal rules. A router can also be designed to support multiple routes.

## 3. Technology stack and architecture

The project's Maven configuration declares Java 25, Spring Boot 4.1.3 and Spring AI 2.1.1. It uses Spring MVC, the Spring AI OpenAI starter, Java components and synthetic in-memory shop data. The configured chat model is supplied through an environment variable.

![Supervisor Pattern architecture — Spring AI](02_Supervisor_Pattern_Architecture.png)

The prototype separates coordination, specialist responsibilities and data retrieval.

| Component | Responsibility |
|---|---|
| SupervisorRest | Accepts the REST request and returns the supervisor's text response |
| SupervisorAgent | Coordinates specialists and combines their answers |
| SupervisorTools | Exposes specialist calls as tools |
| OrdersAgent | Handles order, shipping and delivery enquiries |
| ReturnsAgent | Explains return eligibility and refunds using the demo policy |
| ProductsAgent | Answers questions about products, prices and stock |
| OrderTools / ProductTools | Perform read-only information lookups |
| ShopDummyData | Supplies synthetic in-memory shop information |

These are Java components within a single application, not separately deployed microservices. Persistent conversation memory, a vector database and independent agent networking are not used in this workflow.

## 4. The main design idea: agents exposed as tools

The component I found particularly interesting is SupervisorTools. Rather than exposing the shop's underlying data methods directly to the supervisor, it exposes methods that delegate to specialist components.

There are three delegation methods: askOrdersAgent, askReturnsAgent and askProductsAgent. Each is described using Spring AI's @Tool annotation and accepts a question described using @ToolParam.

Conceptually, this looks like:

```text
Supervisor
    Available tools:
      ask orders specialist
          -> Orders specialist
      ask returns specialist
          -> Returns specialist
      ask products specialist
          -> Products specialist
```

A specialist has its own ChatClient and domain-specific system instructions. The supervisor registers the delegation tools on its ChatClient. The individual specialists register only the business lookup tools they need.

Spring AI's tool-calling mechanism allows a model to request the execution of an application-defined function. Java executes that function and its result is made available to the model.

Here, invoking a supervisor tool calls another AI component, which may in turn request a normal Java data lookup. The specialist returns its answer to the supervisor, rather than taking over the conversation.

This is a useful example of two levels of tools: agent delegation and business information retrieval.

## 5. How a multi-intent request flows

Consider an illustrative request asking whether a previously delivered item can be returned and whether a replacement product is in stock.

The intended sequence is:

1. The REST endpoint receives the message and passes it to SupervisorAgent.
2. The supervisor identifies the different information needs and requests the relevant specialist tools.
3. The returns specialist looks up the order and considers the delivery date against the demonstration return policy.
4. The products specialist looks up the replacement item's availability.
5. Each specialist returns its answer through SupervisorTools.
6. The supervisor combines these results into one customer-facing response.

The supervisor may request the orders specialist as well when shipping or delivery status is explicitly needed. Its choices are model-driven, so the exact number, order and success of calls must be evaluated rather than assumed.

The return instructions include a date supplied using Java's LocalDate. Eligibility is interpreted by the model using the example policy; it is not a deterministic Java rules engine.

The available business tools are read-only lookups. The prototype cannot actually cancel an order, issue a refund, send a return label or update stock.

## 6. What I would test

The following examples describe intended behavior, not recorded execution results.

| Request | Expected behavior |
|---|---|
| Is a named product available? | Consult Products and report retrieved stock information |
| Has my order shipped? | Consult Orders, or ask for the order ID |
| Can I return my order and check the price of another product? | Consult Returns and Products and combine answers |
| What is the weather today? | Explain the supported shop-related topics |
| Look up a nonexistent order | Report that no matching order was found rather than inventing information |
| A tool fails or returns incomplete data | A desirable improvement is to report the limitation and provide a controlled fallback |

The repository includes a Spring Boot context-loading test, but that alone cannot demonstrate the accuracy of delegation or the quality of the combined answer.

Useful next steps are to test single-intent and multi-intent inputs, paraphrases, missing identifiers and tool failures; inspect which specialist tools were requested; and measure latency and token consumption.

## 7. Enterprise considerations and trade-offs

A supervisor is useful when a request spans distinct domains or when the next step depends on earlier results. It can keep each specialist's instructions focused while supporting compound requests.

There is a cost: supervisor calls, specialist calls and nested tool exchanges may increase latency and model usage. Additional calls can also introduce opportunities for incorrect decisions or inconsistent answers. For a simple request, a router or deterministic service may remain the better choice.

Before considering a production deployment, I would add:

- Explicit execution limits and protection against unnecessary repeated specialist calls.
- Authentication, resource ownership checks and authorization independent of prompts.
- Deterministic return eligibility and other binding business rules implemented in Java.
- Tool argument validation and structured specialist results, including failure status.
- Reliable fallback handling for model, mapping and tool failures.
- Appropriate observability of delegation, latency and cost, without logging sensitive requests.
- Tests measuring selection accuracy, combined-answer completeness and tool-call efficiency.

These are proposed improvements. The current prototype does not explicitly implement these application-level controls, and tool descriptions alone do not provide security guarantees.

## 8. My learning takeaway

The most significant difference in this exploration is who coordinates the work.

With the Router Pattern, Java controls the dispatch after the model classifies the request. With the Supervisor Pattern, the model can request the relevant specialist tools, while Spring AI and Java perform the actual calls.

A supervisor does not need to know every detail of the business domain. It needs a clear responsibility, defined capabilities and a mechanism for gathering and synthesizing specialist responses.

The design is a starting point for understanding more advanced agentic workflows. It reinforces a principle that is important to me as a Java developer: AI can help decide what to do next, but the application remains responsible for controlling what it is allowed to do.

## Further reading

- [Spring AI Reference — Tool Calling](https://docs.spring.io/spring-ai/reference/tools/index.html)
- [Spring AI Reference — Agent with ChatClient](https://docs.spring.io/spring-ai/reference/agents/chat-client.html)
- [Spring AI Reference — Agents](https://docs.spring.io/spring-ai/reference/agents/index.html)

Framework APIs and configuration may differ by version. The stack above is taken from the prototype's build configuration.
