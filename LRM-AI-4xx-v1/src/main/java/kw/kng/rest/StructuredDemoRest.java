package kw.kng.rest;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kw.kng.structured.CourseSummary;

												/* CODE 4 */

@RestController
@RequestMapping("/structured")
public class StructuredDemoRest 
{
	/*
	    * Resume Parsing
	    * Quiz Generation
	    * Invoice / Metadata extraction
	    *
	    * */

	// ##################################################################################################################################################
	
	    private final ChatClient chatClient;

	    @Value("classpath:/prompts/few-shot.st")
	    private Resource fewShotPrompt;

	    public StructuredDemoRest(ChatClient.Builder builder) {
	        this.chatClient = builder.build();
	    }
	 // ##################################################################################################################################################
		

	   
	 // ##################################################################################################################################################
		
	    					/* Structured Output from AI modals using Java Objects*/
	    
	    
	    /*
	     			http://localhost:8080/structured/course-summary?topic=java
	     */
	    @GetMapping("/course-summary")
	    public CourseSummary courseSummary(@RequestParam String topic) {
	        String prompt = """
	                Create a course summary for a beginner-friendly course on "%s".
	                Include a title, the difficulty level, a list of 4-6 learning objectives,
	                and the estimated number of hours to complete the course.
	                """.formatted(topic);
	        CourseSummary courseSummary = chatClient
	        							  .prompt()
	        							  .user(prompt)
	        							  .call()
	        							  .entity(CourseSummary.class);

	        System.out.printf("COURSE SUMMARY: " + courseSummary.title());
	        return courseSummary;
	    }
	 // ##################################################################################################################################################
		
	    
	    
	    
}
