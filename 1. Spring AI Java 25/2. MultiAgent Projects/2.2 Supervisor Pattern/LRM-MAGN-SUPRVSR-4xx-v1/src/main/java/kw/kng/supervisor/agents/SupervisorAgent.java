package kw.kng.supervisor.agents;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;

import kw.kng.supervisor.tools.SupervisorTools;

/*
 	-> Supervisor Approach is like a team leader kind of approach.
 	
 	-> Supervisor Agent does not answer any of the question send by the end user. 
 	It will do the following:
 	1. READ -> Instead it will spot whether there are multiple questions asked by the end user.
 	2. ASK -> It will ask the colleague agents (Single/ multiple agents it will ask depending on the question framed by the end user) their respective question and get the respective answers from its colleague.
 	3. COLLECT -> Combine the answers.
 	4. Write -> Write the combined answers into a single reply.
 	
 	-> Router Pattern: It is faster, cheaper and predictable.
 	
 	-> Supervisor Pattern: It is flexible, slower, less predictable. 
 	
 	-> SpecialistTools.java: Here we are exposing our entire agents as a tool for the supervisor agent to use.
 	
 */
@Component
public class SupervisorAgent 
{
	
	// ##################################################################################################################################################
												// LOGGER	
    private static final Logger log = LoggerFactory.getLogger(SupervisorAgent.class);
    // ##################################################################################################################################################

    
    
    // ##################################################################################################################################################
												// INSTRUCTIONS
   
    // System instruction
    private static final String INSTRUCTIONS = """
            You are the support supervisor for an online shop.
            You do not know any order, product or policy details yourself.
            Ask the right specialist for each part of the customer's message.
            If the message has several questions, ask each specialist that is needed.
            Then write one short, friendly reply that combines their answers.
            If no specialist fits, say you can only help with orders, returns and products.
            """;
    // ##################################################################################################################################################

    
	// ##################################################################################################################################################
										// CONSTRUCTOR INJECTIONS
    private final ChatClient chatClient;
    private final SupervisorTools supervisorTools;

    public SupervisorAgent(ChatClient.Builder chatClientBuilder, SupervisorTools supervisorTools) 
    {
        this.chatClient = chatClientBuilder.defaultSystem(INSTRUCTIONS) //Supervisor Agent -> System Instruction applied here.
                						   .build();
        this.supervisorTools = supervisorTools;
    }
    // ##################################################################################################################################################


    // ##################################################################################################################################################

    public String handleSupervision(String message) 
    {
        log.info("[SupervisorAgent] working on: {}", message);
        return chatClient.prompt()
                		 .user(message)
                		 /*
   		 					@Tool-> identifies a Java method as a tool that can be made available to the Large Language Model (LLM),
   		  					@ToolParam -> provides descriptive metadata about the input parameter expected by an AI-callable tool
                		  */
                		 .tools(supervisorTools) //Here we are exposing our entire agents as a tool for the supervisor agent to use.
                		 .call()
                		 .content();
    }
    
    // ##################################################################################################################################################

}
