# Agentic AI Patterns with Java & Spring AI — Part 1: The Router Pattern

*Let the LLM understand the request. Let Java decide which component handles it.*

As part of my ongoing exploration of Generative AI and Agentic AI in the Java ecosystem, I have been working through a small customer-support prototype that demonstrates the Router Pattern.

One question motivated this exploration: how can a single AI-powered application handle several different responsibilities without giving one LLM prompt every instruction and every business tool?

The Router Pattern offers an approach worth understanding.

## 1. What is the Router Pattern?

Imagine an online store receiving questions about shipping, product availability and refunds through a single support interface. Each question requires different instructions and access to different information.

A router first identifies the type of request and then passes it to the component best suited to handle it. In an LLM-backed application, the classification can be semantic rather than based exclusively on predefined keywords.

In my learning prototype, an LLM classifies the request, while ordinary Java code selects the next handler. This distinction is important: the classification is probabilistic, but the dispatch for a valid category follows explicit application logic.

This is a rule-governed routing workflow with specialist AI components, rather than a fully autonomous system in which agents independently coordinate with each other.

## 2. The technology stack

The project's Maven configuration declares Java 25, Spring Boot 4.1.3 and Spring AI 2.1.1. It uses Spring MVC for the REST interface, Spring AI's ChatClient for model interaction, an OpenAI chat model, and Java records for data transfer.

The example works with synthetic shop information held in memory. A production database, a vector store, persistent conversation memory and separate agent microservices are outside its current scope.

## 3. Architecture

![Router pattern architecture](02_Router_Pattern_Architecture.png)

The prototype has four AI components:

| Component | Responsibility | Available business tools |
|---|---|---|
| Triage | Identify the request category | None |
| Orders | Answer order and shipping questions | Order lookup |
| Returns | Explain return and refund policy | Order lookup |
| Products | Answer price and availability questions | Product lookup |

A request enters through a REST endpoint. The triage component uses the model to classify the request into one of four categories: orders, returns, products or unknown. It also returns a short explanation of its choice.

The Java controller reads that structured result and dispatches the original message to exactly one specialist. If the category is unknown, Java returns a predefined response rather than calling another AI component.

Each specialist has its own system instructions. Orders and returns receive access to the order lookup function, while products receives the product lookup function. The specialist can request a lookup and use the returned data to formulate an answer.

The application returns the selected category, the classification explanation and the answer. The explanation is useful for debugging, but it is not proof that the classification is correct.

## 4. From language to a typed routing decision

A central design choice is converting model output into a Java record rather than treating unrestricted text as the routing instruction.

The triage component asks Spring AI to map the model response into a typed result containing a category enum and a short reason. The controller then uses a Java switch expression to select the handler.

Here is the idea in simplified, illustrative pseudocode:

```text
decision = classify(request)

if decision is invalid:
    reject or handle classification failure

otherwise:
    dispatch to the handler registered for decision.category
    or respond with a fixed message for an unsupported category
```

The explicit invalid-output handling above is a recommended addition, not a feature already present in my prototype. The actual controller switches directly on the category; mapping errors and null values need additional handling.

The model does not generate arbitrary Java method names or decide which application service to execute outside the available routing branches.

## 5. Connecting specialized AI components to Java tools

Routing alone cannot answer a question that depends on current order information or product stock. The selected component needs a reliable source of data.

Spring AI tool calling lets Java methods be exposed to the model using descriptive metadata. The model can request a tool call with arguments; the application framework executes the corresponding method and supplies the result back to the model.

For example, a product specialist can request a product lookup instead of guessing its price. An order specialist can request an order lookup. The returns specialist also uses order information to reason about delivery dates and a demonstration return policy.

The return-policy decision in this prototype is prompted model behavior, not a deterministic Java eligibility check. The tools perform read-only lookups; they do not actually cancel orders, issue refunds or update inventory.

This separation helped me understand that an AI component is more useful when it has a clearly defined responsibility and controlled access to relevant application capabilities.

## 6. What I would verify in the prototype

The following examples describe intended behavior, not recorded test results.

| Example input | Expected category | Expected behavior |
|---|---|---|
| Can you tell me whether my order has shipped? | ORDERS | Ask for an order identifier if missing |
| Can I get a refund for a delivered item? | RETURNS | Request order details to assess the policy |
| Is this item available in stock? | PRODUCTS | Request or look up the relevant product |
| Who won yesterday's football match? | UNKNOWN | Return the predefined unsupported-topic message |
| What is the delivery status, and can I return it? | ORDERS | The prompt prefers the first intent; the other may need a follow-up |

Classification can still be wrong, so these scenarios should be tested with paraphrases, ambiguous requests and adversarial inputs. An unknown route avoids a second specialist invocation, but the initial classification still requires a model call. A supported route involves classification and specialist invocation, with potentially additional model/tool exchanges.

The prototype contains a Spring Boot context-loading test; that alone does not establish routing accuracy, tool correctness or end-to-end reliability.

## 7. Where this approach fits — and where it does not

The pattern is a useful candidate when incoming requests can be grouped into reasonably distinct categories. Customer support, IT help desks and document-processing systems are potential use cases.

It can help organize instructions, tools and responsibilities. But adding routing also introduces latency, model cost and the possibility of sending a request to the wrong specialist. A simple rule-based router may be preferable when the input is predictable.

Before considering a production deployment, I would focus on:

- Evaluating classification accuracy on a representative set of requests.
- Validating typed outputs and handling timeouts, mapping failures and ambiguous intents.
- Separating refund eligibility and other policy decisions into deterministic business services.
- Enforcing authentication, order ownership and tool-level authorization independently of prompts.
- Avoiding unnecessary logging of customer messages or model-supplied explanations.
- Measuring model calls, tool usage, latency and cost rather than assuming routing is cheaper.
- Moving orchestration into a dedicated service as the application grows.

## 8. My takeaway

The most valuable idea I took from this pattern is that agentic application design does not require giving the model unrestricted control.

An LLM can help interpret natural language. Java can constrain the possible routes and execute known application logic. Tools can provide relevant data. Together, these responsibilities form a more understandable starting point for learning AI workflows.

This is part one of my exploration of Agentic AI patterns using Java and Spring AI. Next, I plan to compare routing with other forms of orchestration and understand when each approach is appropriate.

## Further reading

- [Spring AI — Workflow Pattern Examples](https://docs.spring.io/spring-ai/reference/agents/patterns.html)
- [Spring AI — Agents](https://docs.spring.io/spring-ai/reference/agents/index.html)
