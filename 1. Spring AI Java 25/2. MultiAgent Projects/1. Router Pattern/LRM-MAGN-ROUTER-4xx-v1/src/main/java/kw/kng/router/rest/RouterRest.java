package kw.kng.router.rest;

import kw.kng.router.agents.*;
import kw.kng.router.dto.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/router")
public class RouterRest 
{
	// ##################################################################################################################################################
												// CONSTRUCTOR INJECTIONS
    private final TriageAgent triageAgent;
    private final OrdersAgent ordersAgent;
    private final ReturnsAgent returnsAgent;
    private final ProductsAgent productsAgent;

    public RouterRest(TriageAgent triageAgent, OrdersAgent ordersAgent, ReturnsAgent returnsAgent, ProductsAgent productsAgent) 
    {
        this.triageAgent = triageAgent;
        this.ordersAgent = ordersAgent;
        this.returnsAgent = returnsAgent;
        this.productsAgent = productsAgent;
    }
    // ##################################################################################################################################################

    // ##################################################################################################################################################

    /*
	  ============================================================
	  AI AGENT - ROUTING PATTERN
	  ============================================================
	 
	  Description:
	 
	  -> This endpoint implements an AI-based classification and
	  Java-based routing mechanism.
	 
	  -> The Triage Agent acts like a front desk receptionist.
	  It understands the user's request and identifies which
	  specialized agent is responsible for handling it.
	 
	  Responsibilities:
	 
	  1. Receive the user's message through the REST endpoint.
	  2. Classify the message using the Triage Agent (LLM).
	  3. Route the message to the appropriate specialized agent
	     using a Java switch expression.
	  4. Collect the answer from the selected agent.
	  5. Return a structured response to the client.
	 
	  Architectural Pattern:
	  AI Agent Routing Pattern.
	 
	  Classification : AI / LLM
	  Routing        : Deterministic Java logic
	  Orchestration  : REST Controller
	 
	  ============================================================
	 
	 */
    @GetMapping("/ask")
    public RouterResponseRecord ask(@RequestParam String message) 
    {
    	  /*
         	STEP 1: CLASSIFY THE USER'S MESSAGE
         
          -> Pass the original user message to the Triage Agent.
         
          -> The Triage Agent uses Spring AI's ChatClient to send
          the message to the configured LLM along with predefined
          system instructions.
         
          -> The LLM classifies the message into one of the
          following categories:
         
          ORDERS   -> Order status, tracking, shipping, delivery.
          RETURNS  -> Returns, refunds and cancellations.
          PRODUCTS -> Product details, prices and stock.
          UNKNOWN  -> Requests outside the supported categories.
         
         -> The LLM response is mapped into the Triage Java record, which contains:
         
          category -> Identified category.
          reason   -> Explanation for selecting the category.
         
          -> The Triage Agent is responsible only for classification. It does not directly invoke the specialized agents.
         */
        TriageRecord triage = triageAgent.classify(message);

        String answer = switch (triage.category()) 
        {
        	// Same as enumerator define in CategoryEnum.java
            case ORDERS -> ordersAgent.orderAnswer(message);
            case RETURNS -> returnsAgent.returnAnswer(message);
            case PRODUCTS -> productsAgent.productAnswer(message);
            /*
              No need to create an agent for this. Otherwise tokens will be unwantedly consumed.
              We are handling the unknow case by simple java
             */
            case UNKNOWN -> "Sorry, I can only help with orders, returns and products.";
        };

        /*
          STEP 2: CONSTRUCT THE FINAL RESPONSE
         
          -> Create a RouterResponse object containing:
         
          1. category -> Category identified by the Triage Agent.
          2. reason   -> Reason provided by the Triage Agent.
          3. answer   -> Response from the selected agent or
                         the predefined fallback message.
         
          -> Since this endpoint belongs to a @RestController,
          Spring Boot serializes the returned object into
          a JSON response and sends it back to the client.
         
         */
        return new RouterResponseRecord(triage.category(), triage.reason(), answer);
    }
    // ##################################################################################################################################################


}
