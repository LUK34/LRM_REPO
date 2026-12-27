package kw.kng.advisors;


import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.prompt.Prompt;

												/* CODE 7 */
public class PersonaAdvisor implements BaseAdvisor 
{

	// ##################################################################################################################################################
											// CONSTRUCTOR INJECTIONS 
	
    String persona;
    int order;

    public PersonaAdvisor(String persona, int order)
    {
        this.persona = persona;
        this.order = order;
    }
    
 // ##################################################################################################################################################
    

 // ##################################################################################################################################################
    									// BEFORE METHOD

    /*
     	Ability to define LOGIC that should happen BEFORE the actual REQUEST is processed by the AI Model.
     	Can be used for personal logic.
     */
    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) 
    {
        Prompt augmented = chatClientRequest.prompt()
        									//The below code is going to APPEND the below lines to the already existing SYSTEM message if any.
                							.augmentSystemMessage("You are " + persona + ". Stay in character while answering" +
                													". Answer about the topic in 2 lines max.");
        

        return chatClientRequest.mutate() // This will create a copy of the exitsing request.
        						.prompt(augmented) // Add the new APPENDED portion.
        						.build();// This will return a new instance for chatClient request.
    }

 // ##################################################################################################################################################

 // ##################################################################################################################################################
    										// AFTER METHOD
    
    /*
 		Ability to define LOGIC that should happen AFTER you get the response from the AI Model is MODIFIED.
     */
    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) 
    {
        return chatClientResponse; // dont return `null` as the output. Otherwise in the browser you will see -> WhiteLabel Error.
    }
    // ##################################################################################################################################################

    // ##################################################################################################################################################
    										// GET ORDER METHOD

    /*
    	Used to get the order that was passed into the constructor.
     */
    @Override
    public int getOrder() 
    {
        return order;
    }
    // ##################################################################################################################################################

}
