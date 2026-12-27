package kw.kng.advisors;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import reactor.core.publisher.Flux;

														/* CODE 9 */
public class TimingAdvisor implements CallAdvisor, StreamAdvisor 
{

    private static final Logger log = LoggerFactory.getLogger(TimingAdvisor.class);
    
    // ##################################################################################################################################################
													// CONSTRUCTOR INJECTIONS 
    private final int order;

    public TimingAdvisor(int order) 
    {
        this.order = order;
    }
 // ##################################################################################################################################################
	
    
 // ##################################################################################################################################################
	
    /*
     	 Keeps track of the time that AI respond to. This contain a custom STOPWATCH logic.
     */
    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest,
                                         CallAdvisorChain callAdvisorChain) 
    {
    	/*
    	  NOTE:
    	  We are not using BaseAdvisor. Because if we had used BaseAdvisor we will not have any sort of control
    	  on when the next thing in the stack is invoked.
    	  
    	  -> CallAdvisor is used for NON STREAMING CALLS.
    	 */
    	
        long start = System.currentTimeMillis();
        ChatClientResponse response = callAdvisorChain.nextCall(chatClientRequest);
        log.info(">>>>>>> [TimingAdvisor] call took: " + (System.currentTimeMillis() - start)+" milliseconds.");
        return response;
    }
 // ##################################################################################################################################################
	

 // ##################################################################################################################################################
	
    /*
	 	Returns the name of the advicor only -> TimingAdvisor
     */
    @Override
    public String getName() 
    {
        return "TimingAdvisor";
    }
 // ##################################################################################################################################################
	
    
 // ##################################################################################################################################################
	
    /*
		Used to get the order that was passed into the constructor.
     */
    @Override
    public int getOrder() 
    {
        return order;
    }
 // ##################################################################################################################################################
	
    
 // ##################################################################################################################################################
	
    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest chatClientRequest,
                                                 StreamAdvisorChain streamAdvisorChain) 
    {
    	/*
    	
    	 -> StreamAdvisor is used for RESPONSES that comes back over a period of time in pieces.
    	 
    	 */
        long start = System.currentTimeMillis();
        return streamAdvisorChain.nextStream(chatClientRequest)
                				 .doOnComplete(() -> log.info(">>>>>>>  [TimingAdvisor] stream took: " + (System.currentTimeMillis() - start)+" milliseconds."));
    }
 // ##################################################################################################################################################
	
}
