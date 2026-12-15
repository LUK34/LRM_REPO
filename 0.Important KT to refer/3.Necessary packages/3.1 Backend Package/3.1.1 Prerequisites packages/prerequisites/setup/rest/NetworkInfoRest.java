package kw.kng.prerequisites.setup.rest;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kw.kng.prerequisites.setup.dto.HostInfoDto;
import kw.kng.prerequisites.setup.dto.NetworkInterfaceDto;
import kw.kng.prerequisites.setup.service.NetworkInfoService;

@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(prefix = "kng.prerequisites", name = "diagnostics.rest.enabled", havingValue = "true")
@RestController
@RequestMapping("/api/prerequisites/network")
public class NetworkInfoRest {

	private final NetworkInfoService networkInfoService;

	public NetworkInfoRest(NetworkInfoService networkInfoService) 
	{

		this.networkInfoService = networkInfoService;
	}

	/**
	 * Returns general information about the current application server.
	 */
	@GetMapping("/host")
	public ResponseEntity<HostInfoDto> getHostInfo() throws UnknownHostException, SocketException {

		return ResponseEntity.ok(networkInfoService.getHostInfo());
	}

	/**
	 * Returns all network interfaces detected by the JVM.
	 */
	@GetMapping("/interfaces")
	public ResponseEntity<List<NetworkInterfaceDto>> getNetworkInterfaces() throws SocketException {

		return ResponseEntity.ok(networkInfoService.getNetworkInterfaces());
	}
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   REST controller for network diagnostics:
 *       GET /api/prerequisites/network/host        HostInfoDto (host, OS, Java, user, all adapters)
 *       GET /api/prerequisites/network/interfaces  List<NetworkInterfaceDto>
 *
 * WHEN IT EXISTS
 *   Only with kng.prerequisites.diagnostics.rest.enabled=true (@ConditionalOnProperty).
 *
 * HOW IT WORKS (classic controller -> service layering)
 *   - @RestController = @Controller + @ResponseBody: return values are written as JSON by Jackson.
 *   - @RequestMapping on the class sets the common path prefix; @GetMapping on each method adds its part.
 *   - The controller holds no logic: it delegates to NetworkInfoService (injected through the
 *     constructor) and wraps the result in ResponseEntity.ok(...) = HTTP 200.
 *   - The checked exceptions (UnknownHostException, SocketException) are declared with "throws"; if one
 *     occurs, the global exception handler answers 500 without exposing details.
 *
 * SECURITY
 *   The answers contain IP and MAC addresses and the OS user name: restrict these endpoints to
 *   administrators in the application's security configuration, and keep them disabled in production
 *   unless they are needed.
 */
