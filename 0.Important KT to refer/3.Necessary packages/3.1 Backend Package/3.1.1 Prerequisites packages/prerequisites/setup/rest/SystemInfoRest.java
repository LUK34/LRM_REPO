package kw.kng.prerequisites.setup.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kw.kng.prerequisites.setup.dto.ApplicationInfoDto;
import kw.kng.prerequisites.setup.dto.DatabaseInfoDto;
import kw.kng.prerequisites.setup.dto.JvmInfoDto;
import kw.kng.prerequisites.setup.dto.MemoryInfoDto;
import kw.kng.prerequisites.setup.service.SystemInfoService;

@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(prefix = "kng.prerequisites", name = "diagnostics.rest.enabled", havingValue = "true")
@RestController
@RequestMapping("/api/prerequisites/system")
public class SystemInfoRest {

	private final SystemInfoService systemInfoService;

	public SystemInfoRest(SystemInfoService systemInfoService) {

		this.systemInfoService = systemInfoService;
	}

	@GetMapping("/application")
	public ResponseEntity<ApplicationInfoDto> getApplicationInfo() {

		return ResponseEntity.ok(systemInfoService.getApplicationInfo());
	}

	@GetMapping("/jvm")
	public ResponseEntity<JvmInfoDto> getJvmInfo() {

		return ResponseEntity.ok(systemInfoService.getJvmInfo());
	}

	@GetMapping("/memory")
	public ResponseEntity<MemoryInfoDto> getMemoryInfo() {

		return ResponseEntity.ok(systemInfoService.getMemoryInfo());
	}

	@GetMapping("/database")
	public ResponseEntity<DatabaseInfoDto> getDatabaseInfo() {

		return ResponseEntity.ok(systemInfoService.getDatabaseInfo());
	}
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   REST controller for runtime diagnostics:
 *       GET /api/prerequisites/system/application   ApplicationInfoDto
 *       GET /api/prerequisites/system/jvm           JvmInfoDto
 *       GET /api/prerequisites/system/memory        MemoryInfoDto
 *       GET /api/prerequisites/system/database      DatabaseInfoDto
 *
 * WHEN IT EXISTS
 *   Only with kng.prerequisites.diagnostics.rest.enabled=true (@ConditionalOnProperty).
 *
 * HOW IT WORKS
 *   Thin controller: each method calls SystemInfoService and returns HTTP 200 with the DTO as JSON.
 *   Keeping logic in the service makes it reusable (for example from a scheduled job) and testable
 *   without HTTP.
 *
 * RELATION TO THE STARTUP CHECKERS
 *   The checkers write similar information to the log ONCE at startup; these endpoints return CURRENT
 *   values on demand.
 *
 * SECURITY
 *   Restrict to administrators in the security configuration. Spring Boot Actuator (/actuator/health,
 *   /actuator/info, /actuator/metrics) offers similar, standard endpoints worth considering.
 */
