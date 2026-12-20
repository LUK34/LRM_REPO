package kw.kng.rest;


import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kw.kng.advisors.DisclaimerAdvisor;
import kw.kng.advisors.PersonaAdvisor;
import kw.kng.advisors.TimingAdvisor;
import reactor.core.publisher.Flux;

															/* CODE 6 */
@RestController
@RequestMapping("/api/advisors")
public class AdvisorsDemoRest 
{

	// ##################################################################################################################################################
												// CONSTRUCTOR INJECTIONS 
    private final ChatClient chatClient;

    public AdvisorsDemoRest(ChatClient.Builder builder) 
    {
        this.chatClient = builder.build();
    }
    // ##################################################################################################################################################
	
    
    // ##################################################################################################################################################
												// LOGGING ADVISOR EXAMPLE
    
    @GetMapping(value = "/logging")
    public String loggingAdvisor(@RequestParam String topic) 
    {
    	/*
    	  This advisor will tell you what is gone as an input and what you will gain as an output in the form of logs.
    	  SimpleLoggerAdvisor will log in DEBUG Mode.
    	*/
    	
    	// Sender -> REQUEST -> ADVISOR <- RESPONSE <- AI
        SimpleLoggerAdvisor advisor = SimpleLoggerAdvisor.builder()
                										 .requestToString(request -> "SENDING PROMPT: "+ request.prompt().getContents())
                										 .responseToString(response -> "GOT BACK: " + response.getResult().getOutput().getText())
                										 .build();
        return chatClient.prompt()
                		 .user("Tell me a fun fact about this in 2 lines : " + topic)
                		 //.advisors(new SimpleLoggerAdvisor())
                		 .advisors(advisor)
                		 .call()
                		 .content();
    }

    // ##################################################################################################################################################
	
    // ##################################################################################################################################################
											// SAFEGUARD ADVISOR EXAMPLE
    
    @GetMapping(value = "/safeguard")
    public String safeguardAdvisor(@RequestParam String topic) 
    {
    	/*
    	  This advisor will block a list of sensitive word
    	 */
        SafeGuardAdvisor safeGuardAdvisor = SafeGuardAdvisor.builder()
                											.sensitiveWords(List.of("password", "credit card","shit","shucks"))
                											.failureResponse("I'm sorry, can't help you with that")
                											.build();

        return chatClient.prompt()
                		.user("Tell me a fun fact about this in 2 lines : " + topic)
                		//.advisors(new SimpleLoggerAdvisor())
                		.advisors(safeGuardAdvisor)
                		.call()
                		.content();
    }
    // ##################################################################################################################################################
												// CUSTOM ADVISOR -> SINGLE ADVISOR -> BEFORE METHOD EXAMPLE
    
    //    1. persona    2. question
    //    http://localhost:8080/api/advisors/persona?persona=senior engineer&question=what is java?
    // Custom advisor --> mutate the request
    @GetMapping(value = "/persona")
    public String persona(@RequestParam String persona, @RequestParam String question) 
    {
    	/*
  	  		This advisor is a custom advisor for the organisation. This advisor will mutate the request.
  	  		Mutate here means add additional information based on the request that is given.
    	 */
        return chatClient.prompt()
                		 .user(question)	
                		 //.advisors(new SimpleLoggerAdvisor())
                		 .advisors(new PersonaAdvisor(persona, 0)) // Refer PersonaAdvisor.java (kw.kng.advisors package) -> code 7
                		 .call()
                		 .content();
    }
 // ##################################################################################################################################################
	
 // ##################################################################################################################################################
										// CUSTOM ADVISOR -> SINGLE ADVISOR -> AFTER METHOD EXAMPLE
   
    @GetMapping(value = "/disclaimer")
    public String disclaimer(@RequestParam String question) 
    {
        return chatClient.prompt()
                		 .user(question)
                		 .advisors(new DisclaimerAdvisor(0)) //Refer DisclaimerAdvisor.java (kw.kng.advisors package) -> code 8
                		 .call()
                		 .content();
    }
 // ##################################################################################################################################################


// ##################################################################################################################################################
    										// CUSTOM ADVISOR -> SINGLE ADVISOR -> TIMING ADVISOR

    @GetMapping(value = "/timing")
//    public String timing(@RequestParam String question) {
    public Flux<String> timing(@RequestParam String question)
    {
        return chatClient.prompt()
        				 .user(question)
        				 .advisors(new TimingAdvisor(0))
        				 .stream() //Refer `StreamingDemoRest.java` notes + TimingAdvisor.java (kw.kng.advisors package) -> code 9
        				 .content();
    }
 // ##################################################################################################################################################

    

 // ##################################################################################################################################################
    										// CUSTOM ADVISOR -> MULTIPLE ADVISORS -> Chaining multiple advisors

    @GetMapping(value = "/chained")
    public String chained(@RequestParam String persona, @RequestParam String question) 
    {
        return chatClient.prompt()
        				 .user(question)
        				 //.advisors(new SimpleLoggerAdvisor())
        				 .advisors(
        						 	new TimingAdvisor(0),
        						 	new PersonaAdvisor(persona, 1),
        						 	new SimpleLoggerAdvisor(-1),
        						 	new DisclaimerAdvisor(5))
        				 .call()
        				 .content();
    }
 // ##################################################################################################################################################

    
    
 // ##################################################################################################################################################
    						// CUSTOM ADVISOR -> MULTIPLE ADVISORS + streaming -> Chaining multiple advisors
    
    @GetMapping(value = "/stream")
    public Flux<String> stream(@RequestParam String persona, @RequestParam String question)
    {
        return chatClient.prompt()
                		 .user(question)
                		 .advisors(
                				 	new TimingAdvisor(0),
                				 	new PersonaAdvisor(persona, 1))
                		 .stream() //Refer `StreamingDemoRest.java` notes. Whenever you use `.stream()` -> the code should be wrapped in flux.
                		 .content();
    }
 // ##################################################################################################################################################

}
