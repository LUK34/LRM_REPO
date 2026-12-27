package kw.kng.supervisor.agents;


import kw.kng.shopDummy.tools.OrderTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;


/*
 	---------------------------------
 	Order Agent
 	---------------------------------
 	-> Description:
 	Agent responsible for Trackng and delivery.
 */
@Component
public class OrdersAgent 
{
	
	// ##################################################################################################################################################
												// LOGGER
		private static final Logger log = LoggerFactory.getLogger(OrdersAgent.class);
    // ##################################################################################################################################################
    
    
    // ##################################################################################################################################################
											// INSTRUCTIONS
		
		// System instruction
		private static final String INSTRUCTIONS = """
		You are the orders specialist for an online shop.
		You answer questions about order status and shipping.
		Always use the lookupOrder tool to get real order details. Never guess.
		If the customer did not give an order ID, ask for it.
		If the message is about anything else, say you can only help with orders.
		Keep the answer short and friendly.
		""";
	// ##################################################################################################################################################

 
    // ##################################################################################################################################################
											// CONSTRUCTOR INJECTIONS
	private final ChatClient chatClient;
	private final OrderTools orderTools;
	
	public OrdersAgent(ChatClient.Builder chatClientBuilder, OrderTools orderTools) 
	{
		this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS) //Order Agent -> System Instruction applied here.
										   .build();
		this.orderTools = orderTools;
		
	}
	// ##################################################################################################################################################
    
	
	// ##################################################################################################################################################
    public String orderAnswer(String question) 
    {
        log.info("[OrderAgent] working on: {}", question);
        return chatClient.prompt()
                		 .user(question)
                		 /*
      		 				@Tool-> identifies a Java method as a tool that can be made available to the Large Language Model (LLM),
      		  				@ToolParam -> provides descriptive metadata about the input parameter expected by an AI-callable tool
                		  */
                		 .tools(orderTools)
                		 .call()
                		 .content();
    }
    // ##################################################################################################################################################


}
