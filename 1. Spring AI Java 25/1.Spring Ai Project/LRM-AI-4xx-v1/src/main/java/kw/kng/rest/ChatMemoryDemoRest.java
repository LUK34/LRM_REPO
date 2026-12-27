
package kw.kng.rest;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

										/* CODE 10 */

/**
 * REST controller demonstrating conversational memory using
 * the Spring AI Session API.
 *
 * Technology Stack:
 * - Java 25
 * - Spring Boot 4.1.3
 * - Spring AI 2.1.1
 *
 * Large Language Models (LLMs) are inherently stateless across
 * independent requests. They do not automatically remember
 * previous conversations unless the relevant context is supplied.
 *
 * This controller implements conversational memory using:
 *
 * 1. SessionService:
 *    Manages conversation sessions and session events.
 *
 * 2. InMemorySessionRepository:
 *    Stores conversation session data in application RAM.
 *
 * 3. SessionAdvisors:
 *    Integrates session management and conversational memory
 *    with the Spring AI ChatClient.
 *
 * 4. EventFilter:
 *    Controls which historical events are selected as context
 *    for subsequent LLM requests.
 *
 * Migration Note:
 * The legacy ChatMemory API was deprecated in Spring AI 2.1.0
 * and is scheduled for removal in Spring AI 3.0.0.
 *
 * This implementation uses the newer Session API instead of:
 * - ChatMemory
 * - MessageWindowChatMemory
 * - ChatMemoryRepository
 * - InMemoryChatMemoryRepository
 * - MessageChatMemoryAdvisor
 *
 * Limitations:
 * - Conversation history is stored in application RAM.
 * - Session data is lost when the application restarts.
 * - Session data is not shared across application instances.
 * - Suitable primarily for local development and demonstrations.
 */
@RestController
@RequestMapping("/api/memory")
public class ChatMemoryDemoRest {

    /**
     * Spring AI client responsible for constructing prompts,
     * executing advisor chains, communicating with the configured
     * AI model and retrieving generated responses.
     */
    private final ChatClient chatClient;

    /**
     * Application-facing interface for managing conversation
     * sessions and their associated events.
     *
     * SessionService replaces the legacy ChatMemory interface
     * in the newer session-based memory architecture.
     */
    private final SessionService sessionService;

    /**
     * Initializes the session memory infrastructure and ChatClient
     * using constructor-based dependency injection.
     *
     * Spring automatically injects the configured ChatClient.Builder.
     * An explicit @Autowired annotation is not required because
     * this class contains a single constructor.
     *
     * The session service and ChatClient are initialized when
     * Spring creates the controller bean, rather than during
     * every incoming HTTP request.
     *
     * @param builder Spring-managed ChatClient builder used to
     *                configure and construct the ChatClient.
     */
    public ChatMemoryDemoRest(ChatClient.Builder builder) {

        /*
         * STEP 1: Initialize the SessionService.
         *
         * DefaultSessionService is the concrete implementation
         * used to manage conversation sessions.
         *
         * It delegates session storage and retrieval operations
         * to the configured SessionRepository.
         */
        this.sessionService = DefaultSessionService.builder()

                /*
                 * STEP 2: Configure the session repository.
                 *
                 * InMemorySessionRepository stores session data
                 * temporarily in the application's JVM memory.
                 *
                 * No external database, Redis server or other
                 * storage infrastructure is required.
                 *
                 * Each conversation is associated with a session ID,
                 * allowing multiple conversations to maintain
                 * independent histories.
                 *
                 * IMPORTANT:
                 * All stored session data is lost when the
                 * application restarts.
                 */
                .sessionRepository(
                        InMemorySessionRepository.builder()
                                .build()
                )

                // Construct the configured SessionService instance.
                .build();

        /*
         * STEP 3: Configure the ChatClient.
         *
         * The ChatClient is responsible for communicating with
         * the configured Large Language Model.
         */
        this.chatClient = builder

                /*
                 * STEP 4: Register the default session advisors.
                 *
                 * Default advisors are automatically applied to
                 * requests executed through this ChatClient.
                 *
                 * This avoids manually creating and registering
                 * memory advisors inside every REST endpoint.
                 */
                .defaultAdvisors(

                        /*
                         * SessionAdvisors integrates the session
                         * infrastructure with the ChatClient.
                         *
                         * It coordinates responsibilities such as:
                         *
                         * - Session identification.
                         * - Conversation turn management.
                         * - Retrieving historical context.
                         * - Augmenting the current prompt.
                         * - Recording conversation events.
                         */
                        SessionAdvisors.builder(sessionService)

                                /*
                                 * STEP 5: Configure the session
                                 * memory selection policy.
                                 *
                                 * The memory configuration determines
                                 * which historical session events are
                                 * supplied as context to the LLM.
                                 */
                                .memory(memory -> memory

                                        /*
                                         * Select recent session events
                                         * using a last-N event filter.
                                         *
                                         * This helps control the amount
                                         * of historical context supplied
                                         * to the model.
                                         *
                                         * Benefits:
                                         * - Reduces unnecessary context.
                                         * - Helps manage token usage.
                                         * - Helps control API costs.
                                         *
                                         * IMPORTANT:
                                         * EventFilter.lastN(10) is not
                                         * equivalent to permanently
                                         * deleting older messages.
                                         *
                                         * Unlike the legacy
                                         * maxMessages(10) configuration,
                                         * event filtering controls context
                                         * selection rather than imposing
                                         * a strict storage limit.
                                         *
                                         * Events are not necessarily
                                         * equivalent to individual
                                         * chat messages.
                                         *
                                         * This is also not a strict
                                         * token limit.
                                         */
                                        .eventFilter(EventFilter.lastN(10)))

                                // Build the session advisor configuration.
                                .build()
                )

                // Build the final ChatClient instance.
                .build();
    }

    /**
     * Executes a conversational AI request using session memory.
     *
     * Endpoint:
     * GET /api/memory/first
     *
     * Request Parameters:
     *
     * conversationId:
     * Identifies the conversation session whose history should
     * be used for the current request.
     *
     * message:
     * Represents the current question or message submitted
     * by the user.
     *
     * Request Execution Lifecycle:
     *
     * 1. Receive the conversation ID and user message.
     * 2. Construct a new ChatClient prompt.
     * 3. Associate the prompt with the specified session.
     * 4. Retrieve relevant historical session events.
     * 5. Augment the prompt with conversation context.
     * 6. Execute the request against the AI model.
     * 7. Record the conversation events.
     * 8. Return the generated text response.
     *
     * Example 1:
     *
     * GET /api/memory/first
     *     ?conversationId=LRM001
     *     &message=My name is John
     *
     * Expected Response:
     * Nice to meet you, John.
     *
     * Example 2:
     *
     * GET /api/memory/first
     *     ?conversationId=LRM001
     *     &message=What is my name?
     *
     * Expected Response:
     * Your name is John.
     *
     * Using a different conversation ID establishes a separate
     * conversation context.
     *
     * Security Note:
     * In production applications, verify that the authenticated
     * user owns the requested conversation ID before allowing
     * access to its session history.
     *
     * @param conversationId Unique identifier of the conversation
     *                       session within the configured repository.
     *
     * @param message Current user message or question.
     *
     * @return AI-generated text based on the current message
     *         and the selected conversation history.
     */
    @GetMapping("/first")
    public String chatMemoryFirst(
            @RequestParam String conversationId,
            @RequestParam String message) {

        return chatClient

                /*
                 * STEP 1: Create a new prompt specification.
                 *
                 * Each invocation constructs a new request
                 * for communication with the AI model.
                 */
                .prompt()

                /*
                 * STEP 2: Add the current user message.
                 *
                 * This represents the question or instruction
                 * submitted by the user.
                 */
                .user(message)

                /*
                 * STEP 3: Associate the request with a session.
                 *
                 * SessionAdvisors.session(conversationId)
                 * supplies the session identifier to the
                 * configured session advisors.
                 *
                 * The advisors use this identifier to retrieve
                 * the appropriate conversation history and
                 * associate new events with the same session.
                 *
                 * Same conversation ID:
                 * Continues an existing conversation.
                 *
                 * Different conversation ID:
                 * Uses a separate conversation context.
                 */
                .advisors(SessionAdvisors.session(conversationId))

                /*
                 * STEP 4: Execute the synchronous AI request.
                 *
                 * Spring AI executes the configured advisor
                 * chain and communicates with the AI model.
                 *
                 * This is a non-streaming request.
                 */
                .call()

                /*
                 * STEP 5: Extract the generated text content
                 * from the AI response and return it to the
                 * REST API consumer.
                 */
                .content();
    }
}
