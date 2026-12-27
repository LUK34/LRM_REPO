package kw.kng.rest;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

													/* CODE 5 */
@RestController
@RequestMapping("/api/streaming")
public class StreamingDemoRest 
{

	
	// ##################################################################################################################################################
							// CONSTRUCTOR INJECTIONS 
    private final ChatClient chatClient;

    public StreamingDemoRest(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }
 // ##################################################################################################################################################
	

 // ##################################################################################################################################################
	
    
    /*
     
     when the user sends the request to AI. Sometimes AI will take some time to process the request,
     if it takes time to process the request then processing the response will also take more time 
     and you have to wait until all the response is generated.
     There is a workaround solution to this and the below code is the workaround solution.
     You can stream the AI response in chunks.  AI will produce the result in chunks
     and we can collect the chunks through the below line of code.
     
     from AI UI UX, we are given the illusion that AI is typing our required response from the request that was sent.
     But in reality, AI is taking the time to process the request and needs time to respond. Hence the below code is important
     
      
     
    	1. If you try in modern browser the data will appear in chunks
    	2. So based on point 1, we will use a very simple bare minimum html page
    		Refer Path: src/main/resources/static/chat.html
    	3. The output in chat.html is not well formated. The idea of this particular streaming java file is	FUNDAMENTAL.
    	This will be applied later on in the project.
    	
     */
    @GetMapping(value = "/sse-stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> courseSummary(@RequestParam String topic) {
        String prompt = """
                Write 5 fun facts about %s, one per line.
                """.formatted(topic);
        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }

 // ##################################################################################################################################################
	
}
