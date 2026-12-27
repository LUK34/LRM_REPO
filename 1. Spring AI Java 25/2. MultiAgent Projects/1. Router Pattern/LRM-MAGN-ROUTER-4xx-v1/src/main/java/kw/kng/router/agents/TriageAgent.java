package kw.kng.router.agents;

import kw.kng.router.dto.TriageRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

/*
 	---------------------------------
	Triage Agent
	---------------------------------
	-> Description:
	This agent is like a front desk receptionist that will intercept the request and will route to the specific agent.
	The routing will be done purely through JAVA.
	
*/
@Component
public class TriageAgent 
{
	// ##################################################################################################################################################
												// LOGGER
    private static final Logger log = LoggerFactory.getLogger(TriageAgent.class);
    // ##################################################################################################################################################
    
    // ##################################################################################################################################################
											// INSTRUCTIONS
    
    // System instruction
    private static final String INSTRUCTIONS = """
            You sort customer messages for an online shop into one category:
            - ORDERS: order status, tracking, shipping, delivery
            - RETURNS: returning an item, refunds, cancellations
            - PRODUCTS: product details, prices, stock
            - UNKNOWN: anything else
            If the message covers several categories, pick the one it asks about first.
            Give a one-sentence reason for your choice.
            """;
    // ##################################################################################################################################################

    // ##################################################################################################################################################
											// CONSTRUCTOR INJECTIONS
    private final ChatClient chatClient;
    public TriageAgent(ChatClient.Builder chatClientBuilder)
    {
        this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS) //Triage Agent -> System Instruction applied here.
        								   .build();
    }
    // ##################################################################################################################################################

    // ##################################################################################################################################################

    public TriageRecord classify(String message) 
    {
        TriageRecord triage = chatClient.prompt()
                				  .user(message)
                				  .call()
                				  .entity(TriageRecord.class);
        log.info("[TriageAgent] working on: {}", message);
        return triage;
    }
    
 // ##################################################################################################################################################

}
