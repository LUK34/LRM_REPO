
package kw.kng.rest;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import kw.kng.memory.ChatMessageView;

											/* CODE 11 */
/**
 * REST controller demonstrating persistent conversational
 * memory using the Spring AI Session API.
 *
 * Technology Stack:
 * - Java 25
 * - Spring Boot 4.1.3
 * - Spring AI 2.1.1
 *
 * Large Language Models (LLMs) do not automatically retain
 * conversation history across independent requests.
 *
 * This controller uses the Session API to store, retrieve
 * and supply historical conversation context to the LLM.
 *
 * Responsibilities:
 *
 * 1. Create and manage conversation sessions.
 * 2. Execute conversational AI requests.
 * 3. Retrieve stored conversation identifiers.
 * 4. Retrieve historical conversation messages.
 * 5. Delete conversation sessions.
 * 6. Support user-specific conversation identifiers.
 *
 * Core Components:
 *
 * ChatClient:
 * Communicates with the configured AI model.
 *
 * SessionService:
 * Manages conversation sessions and session events.
 *
 * SessionAdvisors:
 * Integrates session management and conversational memory
 * into the ChatClient advisor execution lifecycle.
 *
 * EventFilter:
 * Determines which historical session events are supplied
 * as context to the AI model.
 *
 * CreateSessionRequest:
 * Defines the identifier and metadata used when creating
 * a new conversation session.
 *
 * Session:
 * Represents the identity and metadata of a conversation.
 *
 * Persistence:
 *
 * When SessionService is backed by JdbcSessionRepository,
 * conversation data is stored in the configured relational
 * database and can survive application restarts.
 *
 * Migration Note:
 *
 * This implementation replaces the deprecated ChatMemory,
 * ChatMemoryRepository and MessageChatMemoryAdvisor APIs
 * with the newer Session API.
 *
 * Security Note:
 *
 * This controller is intended for learning and demonstration.
 * Session scope and composite conversation identifiers do not
 * replace authentication or user-level authorization.
 */
@RestController
@RequestMapping("/api/persistent")
public class PersistentChatMemoryDemoRest {

    /**
     * Metadata key used to categorize conversation sessions
     * created by this controller.
     *
     * The key must be indexed by the JDBC session repository
     * using the following application.properties configuration:
     *
     * spring.ai.session.repository.jdbc.indexed-attributes=lrm_demo_scope
     */
    private static final String SCOPE_KEY = "lrm_demo_scope";

    /**
     * Metadata value identifying conversation sessions that
     * belong to this persistent chat demonstration.
     *
     * Together, SCOPE_KEY and SCOPE_VALUE allow the application
     * to retrieve sessions associated with this controller.
     *
     * This value is a shared application scope, not a verified
     * user identity or authorization mechanism.
     */
    private static final String SCOPE_VALUE = "persistent-chat";

    /**
     * Spring AI client responsible for constructing prompts,
     * executing advisor chains, communicating with the AI model
     * and retrieving generated responses.
     */
    private final ChatClient chatClient;

    /**
     * Application-facing interface responsible for managing
     * conversation sessions and associated events.
     *
     * SessionService provides operations such as:
     *
     * - Creating conversation sessions.
     * - Finding existing sessions.
     * - Searching sessions by metadata.
     * - Retrieving conversation messages.
     * - Deleting conversation sessions.
     *
     * The SessionService delegates persistence operations
     * to its configured SessionRepository implementation.
     */
    private final SessionService sessionService;

    /**
     * Initializes the ChatClient and session memory infrastructure
     * using constructor-based dependency injection.
     *
     * Spring automatically injects:
     *
     * 1. ChatClient.Builder:
     *    Used to configure and construct the ChatClient.
     *
     * 2. SessionService:
     *    Used to manage conversation sessions.
     *
     * An explicit @Autowired annotation is not required
     * because this class contains a single constructor.
     *
     * When the Spring AI JDBC session starter and a suitable
     * DataSource are configured, Spring Boot can automatically
     * provide the database-backed SessionService.
     *
     * @param builder Spring-managed ChatClient builder.
     * @param sessionService Spring-managed session service.
     */
    public PersistentChatMemoryDemoRest(
            ChatClient.Builder builder,
            SessionService sessionService) {

        /*
         * STEP 1: Store the injected SessionService.
         *
         * The same service is reused across all REST endpoints
         * in this controller.
         */
        this.sessionService = sessionService;

        /*
         * STEP 2: Configure and initialize the ChatClient.
         */
        this.chatClient = builder

                /*
                 * STEP 3: Register default session advisors.
                 *
                 * Default advisors are automatically applied
                 * to requests executed through this ChatClient.
                 *
                 * This avoids creating a new memory advisor
                 * for every incoming REST request.
                 */
                .defaultAdvisors(

                        /*
                         * SessionAdvisors configures the session-related
                         * advisors using the injected SessionService.
                         *
                         * SessionTurnAdvisor:
                         * Manages the conversation turn lifecycle.
                         *
                         * SessionMemoryAdvisor:
                         * Retrieves historical context and records
                         * conversation messages.
                         */
                        SessionAdvisors.builder(sessionService)

                                /*
                                 * STEP 4: Configure the memory policy.
                                 *
                                 * Determines which historical session
                                 * events are supplied as context to
                                 * the AI model.
                                 */
                                .memory(memory -> memory

                                        /*
                                         * Select recent conversation events
                                         * using a last-N event filter.
                                         *
                                         * Benefits:
                                         * - Limits unnecessary model context.
                                         * - Helps control token consumption.
                                         * - Helps reduce model API costs.
                                         *
                                         * IMPORTANT:
                                         *
                                         * EventFilter.lastN(10) is not a
                                         * strict ten-message storage limit.
                                         *
                                         * Events are not necessarily individual
                                         * messages, and the window may expand
                                         * to preserve complete conversation turns.
                                         *
                                         * Older events remain stored in the
                                         * session repository.
                                         *
                                         * This configuration is also not
                                         * a strict token limit.
                                         */
                                        .eventFilter(EventFilter.lastN(10)))

                                // Build the session advisor configuration.
                                .build()
                )

                // Build the final configured ChatClient instance.
                .build();
    }

    /**
     * Executes a conversational AI request using a supplied
     * conversation identifier and user message.
     *
     * Endpoint:
     * GET /api/persistent/first
     *
     * Example:
     * /api/persistent/first?conversationId=LRM001&message=Hello
     *
     * Using the same conversation ID allows subsequent
     * requests to access the selected historical context.
     *
     * Using a different conversation ID creates or accesses
     * a separate conversation session.
     *
     * The actual session initialization and AI execution
     * logic are delegated to the private chat() method.
     *
     * @param conversationId Identifier of the conversation session.
     * @param message Current user message or question.
     * @return AI-generated response based on available context.
     */
    @GetMapping("/first")
    public String chatMemoryFirst(
            @RequestParam String conversationId,
            @RequestParam String message) {

        // Delegate to the reusable conversation execution method.
        return chat(conversationId, message);
    }

    /**
     * Retrieves the conversation identifiers associated
     * with this persistent chat demonstration.
     *
     * Endpoint:
     * GET /api/persistent/conversations
     *
     * Example response:
     *
     * [
     *     "LRM001",
     *     "LRM002",
     *     "USER001:SESSION001"
     * ]
     *
     * Migration Note:
     *
     * The legacy ChatMemoryRepository provided
     * findConversationIds().
     *
     * The Session API instead supports searching sessions
     * using indexed metadata attributes.
     *
     * Therefore, this implementation retrieves sessions
     * matching SCOPE_KEY and SCOPE_VALUE.
     *
     * @return List of conversation session identifiers.
     */
    @GetMapping("/conversations")
    public List<String> getConversations() {

        return sessionService

                /*
                 * STEP 1: Retrieve sessions matching the
                 * configured metadata key and value.
                 *
                 * Metadata:
                 * lrm_demo_scope = persistent-chat
                 */
                .findByMetadata(SCOPE_KEY, SCOPE_VALUE)

                /*
                 * STEP 2: Convert the returned List<Session>
                 * into a Java Stream.
                 */
                .stream()

                /*
                 * STEP 3: Extract the identifier from each session.
                 *
                 * Session::id is a Java method reference.
                 *
                 * Equivalent lambda expression:
                 *
                 * .map(session -> session.id())
                 */
                .map(Session::id)

                /*
                 * STEP 4: Collect the identifiers into an
                 * unmodifiable List<String>.
                 *
                 * Spring MVC serializes the list into JSON.
                 */
                .toList();
    }

    /**
     * Retrieves stored conversation messages associated with
     * the specified conversation identifier.
     *
     * Endpoint:
     * GET /api/persistent/conversations/{conversationId}/messages
     *
     * Example:
     * GET /api/persistent/conversations/LRM001/messages
     *
     * The method first verifies that the requested session
     * exists and belongs to this demonstration scope.
     *
     * The stored Spring AI Message objects are then converted
     * into application-specific ChatMessageView objects.
     *
     * IMPORTANT:
     *
     * getMessages() retrieves messages from the stored session
     * log rather than only the events selected by lastN(10).
     *
     * Stored messages may also include tool-related messages
     * or synthetic summaries if those features are enabled.
     *
     * Production applications should filter internal messages
     * before exposing conversation history to the frontend.
     *
     * @param conversationId Identifier of the conversation.
     * @return List of conversation message DTOs.
     */
    @GetMapping("/conversations/{conversationId}/messages")
    public List<ChatMessageView> getConversationMessages(
            @PathVariable String conversationId) {

        /*
         * STEP 1: Retrieve and validate the requested session.
         *
         * If the session does not exist or belongs to a
         * different demonstration scope, the validation
         * method throws an HTTP 404 response.
         */
        requireDemoSession(
                sessionService.findById(conversationId));

        return sessionService

                /*
                 * STEP 2: Retrieve stored conversation messages.
                 *
                 * No LLM invocation is required for this operation.
                 */
                .getMessages(conversationId)

                // STEP 3: Convert the message collection into a Stream.
                .stream()

                /*
                 * STEP 4: Convert Spring AI Message objects
                 * into application-specific ChatMessageView objects.
                 *
                 * ChatMessageView::from is a method reference.
                 *
                 * Equivalent lambda expression:
                 *
                 * .map(message -> ChatMessageView.from(message))
                 *
                 * Using DTOs reduces coupling between Spring AI
                 * framework objects and the application's REST API.
                 */
                .map(ChatMessageView::from)

                // STEP 5: Collect and return the converted messages.
                .toList();
    }

    /**
     * Deletes an existing conversation session and its
     * associated events from the configured session repository.
     *
     * Endpoint:
     * DELETE /api/persistent/conversations/{conversationId}
     *
     * Example:
     * DELETE /api/persistent/conversations/LRM001
     *
     * The operation first checks whether the session exists.
     * If it exists, its demonstration scope is validated
     * before deletion.
     *
     * If the conversation does not exist, no deletion
     * operation is performed.
     *
     * IMPORTANT:
     *
     * Deleting a session does not automatically delete
     * application logs, external backups or data retained
     * separately by the AI model provider.
     *
     * @param conversationId Identifier of the session to delete.
     */
    @DeleteMapping("/conversations/{conversationId}")
    public void deleteConversation(
            @PathVariable String conversationId) {

        // STEP 1: Retrieve the session metadata.
        Session session = sessionService.findById(conversationId);

        /*
         * STEP 2: Perform deletion only when the session exists.
         *
         * Repeated deletion of an already absent session
         * does not cause another deletion operation.
         */
        if (session != null) {

            // STEP 3: Validate the demonstration scope.
            requireDemoSession(session);

            /*
             * STEP 4: Delete the session and associated events.
             *
             * The SessionService delegates the deletion
             * to its configured repository implementation.
             */
            sessionService.delete(conversationId);
        }
    }

    /**
     * Executes a conversational AI request using a composite
     * conversation identifier derived from a user ID
     * and session ID.
     *
     * Endpoint:
     * GET /api/persistent/users/{userId}/sessions/{sessionId}/chat
     *
     * Example:
     * /api/persistent/users/USER001/sessions/SESSION001/chat?message=Hello
     *
     * Generated conversation identifier:
     * USER001:SESSION001
     *
     * This design allows a single user to maintain multiple
     * logically independent conversation sessions.
     *
     * Examples:
     *
     * USER001:SESSION001
     * USER001:SESSION002
     * USER002:SESSION001
     *
     * Each distinct identifier represents a separate session.
     *
     * Security Note:
     *
     * The supplied userId is not an authenticated identity.
     * Production applications must verify the actual user,
     * session ownership and identifier format.
     *
     * @param userId Identifier of the application user.
     * @param sessionId Identifier of the user's session.
     * @param message Current user message.
     * @return AI-generated conversational response.
     */
    @GetMapping("/users/{userId}/sessions/{sessionId}/chat")
    public String chatWithUserSession(
            @PathVariable String userId,
            @PathVariable String sessionId,
            @RequestParam String message) {

        /*
         * STEP 1: Construct a composite conversation identifier.
         *
         * Format:
         * userId:sessionId
         *
         * Example:
         * USER001:SESSION001
         *
         * This provides logical conversation separation.
         */
        String conversationId = userId + ":" + sessionId;

        /*
         * STEP 2: Delegate to the reusable chat() method.
         *
         * Both conversational REST endpoints use the same
         * session creation and AI execution logic.
         */
        return chat(conversationId, message);
    }

    /**
     * Private reusable method responsible for session initialization
     * and conversational AI execution.
     *
     * This method centralizes the common business logic required
     * by multiple chat endpoints, following the DRY principle
     * (Don't Repeat Yourself).
     *
     * Execution Lifecycle:
     *
     * 1. Find or create the conversation session.
     * 2. Associate metadata with newly created sessions.
     * 3. Validate the session's demonstration scope.
     * 4. Construct the ChatClient prompt.
     * 5. Associate the request with the conversation session.
     * 6. Retrieve selected historical context through advisors.
     * 7. Execute the request against the AI model.
     * 8. Record conversation events through the session advisors.
     * 9. Return the AI-generated text response.
     *
     * @param conversationId Identifier of the target session.
     * @param message Current user message.
     * @return AI-generated text response.
     */
    private String chat(String conversationId, String message) {

        /*
         * STEP 1: Find an existing session or create a new session.
         *
         * If the session already exists, findOrCreate() returns
         * the existing session without replacing its metadata.
         *
         * If the session does not exist, it creates a new one
         * using the supplied CreateSessionRequest.
         */
        Session session = sessionService.findOrCreate(

                /*
                 * CreateSessionRequest uses the Builder
                 * design pattern to configure a new session.
                 */
                CreateSessionRequest.builder()

                        /*
                         * Assign the conversation identifier
                         * as the session identifier.
                         */
                        .id(conversationId)

                        /*
                         * Associate application-specific metadata
                         * with newly created sessions.
                         *
                         * Metadata:
                         * lrm_demo_scope = persistent-chat
                         *
                         * This enables the getConversations()
                         * endpoint to locate sessions created
                         * by this demonstration.
                         */
                        .metadata(SCOPE_KEY, SCOPE_VALUE)

                        // Build the session creation request.
                        .build()
        );

        /*
         * STEP 2: Validate the session.
         *
         * This prevents the controller from using an existing
         * session that belongs to a different application scope.
         */
        requireDemoSession(session);

        return chatClient

                /*
                 * STEP 3: Create a new prompt specification.
                 *
                 * Each request creates a new prompt while
                 * reusing the configured ChatClient instance.
                 */
                .prompt()

                /*
                 * STEP 4: Add the current user message.
                 */
                .user(message)

                /*
                 * STEP 5: Associate the request with the
                 * specified conversation session.
                 *
                 * SessionAdvisors.session(conversationId)
                 * supplies the session identifier to the
                 * session advisors registered earlier.
                 *
                 * The advisors retrieve the selected historical
                 * context and associate new conversation events
                 * with the same session.
                 */
                .advisors(SessionAdvisors.session(conversationId))

                /*
                 * STEP 6: Execute the synchronous AI request.
                 *
                 * Spring AI executes the configured advisor chain
                 * and communicates with the AI model.
                 */
                .call()

                /*
                 * STEP 7: Extract and return the generated text.
                 *
                 * The returned String becomes the REST API response.
                 */
                .content();
    }

    /**
     * Validates that a session exists and belongs to the
     * persistent chat demonstration scope.
     *
     * Validation Conditions:
     *
     * 1. The supplied session must not be null.
     *
     * 2. The session metadata must contain the expected
     *    scope value.
     *
     * Expected Metadata:
     *
     * lrm_demo_scope = persistent-chat
     *
     * If either validation fails, an HTTP 404 Not Found
     * response is generated.
     *
     * This method centralizes session validation so that
     * it can be reused by chat, retrieval and deletion operations.
     *
     * IMPORTANT:
     *
     * Scope validation is not equivalent to verifying
     * authenticated user ownership.
     *
     * @param session Session instance to validate.
     * @throws ResponseStatusException if the session does not exist
     *         or does not match the expected demonstration scope.
     */
    private void requireDemoSession(Session session) {

        /*
         * Java's short-circuit OR operator ensures that
         * session.metadata() is not accessed when session
         * is null, preventing a NullPointerException.
         *
         * Calling equals() on the constant SCOPE_VALUE
         * also safely handles a missing metadata value.
         */
        if (session == null ||
                !SCOPE_VALUE.equals(
                        session.metadata().get(SCOPE_KEY))) {

            /*
             * Generate an HTTP 404 Not Found response.
             *
             * Spring MVC handles ResponseStatusException
             * and translates it into an HTTP error response.
             */
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Conversation not found");
        }
    }
}
