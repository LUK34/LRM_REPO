package kw.kng.prerequisites.setup.rest;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(prefix = "kng.prerequisites", name = "diagnostics.rest.enabled", havingValue = "true")
@RestController
@RequestMapping("/api/system")
public class InstanceInfoRest
{
	  @GetMapping("/instance")
	    public String getInstance() throws UnknownHostException 
	  {

	        InetAddress host = InetAddress.getLocalHost();

	        return "HOST=" + host.getHostName()
	                + ", IP=" + host.getHostAddress();
	    }

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   GET /api/system/instance returns plain text "HOST=<host name>, IP=<address>". When several copies
 *   (instances) of the application run behind a load balancer or API gateway, calling this endpoint
 *   shows WHICH instance answered: handy when testing load balancing or failover.
 *
 * WHEN IT EXISTS
 *   @ConditionalOnProperty: the controller is created only with
 *       kng.prerequisites.diagnostics.rest.enabled=true      (default: false, endpoint does not exist)
 *
 * SECURITY
 *   - It reveals internal host names and IP addresses; enable it only where needed.
 *   - In an application with Spring Security, the path must also be allowed in its security
 *     configuration (for example for administrators only); otherwise it answers 401/403.
 *
 * NOTE
 *   Its path starts with /api/system, unlike the other diagnostics endpoints (/api/prerequisites/...).
 *   Keep that in mind when writing security rules.
 */
