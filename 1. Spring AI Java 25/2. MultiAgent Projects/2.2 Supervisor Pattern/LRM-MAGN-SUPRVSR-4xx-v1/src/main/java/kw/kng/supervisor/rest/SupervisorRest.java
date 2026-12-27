package kw.kng.supervisor.rest;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kw.kng.supervisor.agents.SupervisorAgent;

@RestController
@RequestMapping("/api/supervisor")
public class SupervisorRest 
{
	// ##################################################################################################################################################
											// CONSTRUCTOR INJECTIONS
	
	private final SupervisorAgent supervisorAgent;

    public SupervisorRest(SupervisorAgent supervisorAgent) 
    {
        this.supervisorAgent = supervisorAgent;
    }
    // ##################################################################################################################################################
	
    // ##################################################################################################################################################

    @GetMapping("/ask")
    public String ask(@RequestParam String message) 
    {
        return supervisorAgent.handleSupervision(message);
    }
    // ##################################################################################################################################################

}
