package kw.kng.supervisor.agents;



import kw.kng.shopDummy.tools.ProductTools;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/*
	---------------------------------
	Product Agent
	---------------------------------
	-> Description:
 	Agent Responsible for prices and stock
*/
@Component
public class ProductsAgent 
{
	
	
	// ##################################################################################################################################################
											// LOGGER
    private static final Logger log = LoggerFactory.getLogger(ProductsAgent.class);
    // ##################################################################################################################################################
    
    // ##################################################################################################################################################
									// INSTRUCTIONS
    
    // System instruction
    private static final String INSTRUCTIONS = """
            You are the products specialist for an online shop.
            You answer questions about products, prices and stock.
            Always use the findProduct tool to get real product details. Never guess.
            Only if the message also asks about something else, such as orders or returns, don't answer that part. Just say you can't help with it here.
            You can only look things up and explain. Never offer to do something yourself, like cancelling an order or sending a label.
            Keep the answer short and friendly.
            """;
    // ##################################################################################################################################################

    // ##################################################################################################################################################
								// CONSTRUCTOR INJECTIONS
    private final ChatClient chatClient;
    private final ProductTools productTools;


    public ProductsAgent(ChatClient.Builder chatClientBuilder,
                         ProductTools productTools) 
    {
        this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS) //Product Agent -> System Instruction applied here.
                						   .build();
        this.productTools = productTools;
    }
    // ##################################################################################################################################################
    
    // ##################################################################################################################################################
    public String productAnswer(String question)
    {
        log.info("[ProductsAgent] working on: {}", question);
        return chatClient.prompt()
                		 .user(question)
                		 /*
         		 			@Tool-> identifies a Java method as a tool that can be made available to the Large Language Model (LLM),
         		  			@ToolParam -> provides descriptive metadata about the input parameter expected by an AI-callable tool
                		  */
                		 .tools(productTools) 
                		 .call()
                		 .content();
    }
    // ##################################################################################################################################################
}
