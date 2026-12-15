package kw.kng.prerequisites.setup.service;

import kw.kng.prerequisites.setup.dto.ApplicationInfoDto;
import kw.kng.prerequisites.setup.dto.DatabaseInfoDto;
import kw.kng.prerequisites.setup.dto.JvmInfoDto;
import kw.kng.prerequisites.setup.dto.MemoryInfoDto;

public interface SystemInfoService 
{
	 ApplicationInfoDto getApplicationInfo();

	    JvmInfoDto getJvmInfo();

	    MemoryInfoDto getMemoryInfo();

	    DatabaseInfoDto getDatabaseInfo();

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Contract for runtime information: application, JVM, memory and database status.
 *   Implemented by SystemInfoServiceImpl and used by SystemInfoRest.
 *
 * DESIGN NOTE
 *   None of the methods throws a checked exception: problems (for example a database that cannot be
 *   reached) are reported INSIDE the returned DTO (DatabaseInfoDto.connected = false), so the endpoint
 *   still answers 200 with a useful status instead of an error page.
 */
