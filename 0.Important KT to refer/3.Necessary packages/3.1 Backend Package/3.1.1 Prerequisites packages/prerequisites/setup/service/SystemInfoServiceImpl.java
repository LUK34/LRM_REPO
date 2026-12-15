package kw.kng.prerequisites.setup.service;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.sql.Connection;
import java.sql.DatabaseMetaData;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import kw.kng.prerequisites.setup.dto.ApplicationInfoDto;
import kw.kng.prerequisites.setup.dto.DatabaseInfoDto;
import kw.kng.prerequisites.setup.dto.JvmInfoDto;
import kw.kng.prerequisites.setup.dto.MemoryInfoDto;

@Service
public class SystemInfoServiceImpl implements SystemInfoService {

	private final Environment environment;
	private final ObjectProvider<DataSource> dataSources;

	@Value("${spring.application.name:UNKNOWN}")
	private String applicationName;

	@Value("${server.port:UNKNOWN}")
	private String serverPort;

	public SystemInfoServiceImpl(Environment environment, ObjectProvider<DataSource> dataSources) {

		this.environment = environment;
		this.dataSources = dataSources;
	}

	@Override
	public ApplicationInfoDto getApplicationInfo() {

		ApplicationInfoDto dto = new ApplicationInfoDto();

		dto.setApplicationName(applicationName);
		dto.setServerPort(serverPort);

		String[] profiles = environment.getActiveProfiles();

		if (profiles != null && profiles.length > 0) {
			dto.setActiveProfiles(String.join(",", profiles));
		} else {
			dto.setActiveProfiles("DEFAULT");
		}

		dto.setProcessId(Long.toString(ProcessHandle.current().pid()));

		return dto;
	}

	@Override
	public JvmInfoDto getJvmInfo() {

		JvmInfoDto dto = new JvmInfoDto();

		dto.setJavaVersion(System.getProperty("java.version"));

		dto.setJavaVendor(System.getProperty("java.vendor"));

		dto.setJavaHome(System.getProperty("java.home"));

		dto.setVmName(System.getProperty("java.vm.name"));

		dto.setVmVendor(System.getProperty("java.vm.vendor"));

		dto.setVmVersion(System.getProperty("java.vm.version"));

		RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();

		dto.setUptimeMilliseconds(runtimeMXBean.getUptime());

		dto.setAvailableProcessors(Runtime.getRuntime().availableProcessors());

		return dto;
	}

	@Override
	public MemoryInfoDto getMemoryInfo() {

		MemoryInfoDto dto = new MemoryInfoDto();

		Runtime runtime = Runtime.getRuntime();

		long maxMemory = runtime.maxMemory();

		long totalMemory = runtime.totalMemory();

		long freeMemory = runtime.freeMemory();

		long usedMemory = totalMemory - freeMemory;

		dto.setMaxMemoryBytes(maxMemory);
		dto.setTotalMemoryBytes(totalMemory);
		dto.setFreeMemoryBytes(freeMemory);
		dto.setUsedMemoryBytes(usedMemory);

		long mb = 1024L * 1024L;

		dto.setMaxMemoryMb(maxMemory / mb);
		dto.setTotalMemoryMb(totalMemory / mb);
		dto.setFreeMemoryMb(freeMemory / mb);
		dto.setUsedMemoryMb(usedMemory / mb);

		return dto;
	}

	@Override
	public DatabaseInfoDto getDatabaseInfo() {

		DatabaseInfoDto dto = new DatabaseInfoDto();

        DataSource dataSource = dataSources.getIfUnique();
        if (dataSource == null) {
            dto.setConnected(false);
            dto.setErrorMessage("No unique DataSource configured.");
            return dto;
        }
        try (Connection connection = dataSource.getConnection()) {

			DatabaseMetaData metadata = connection.getMetaData();

			dto.setConnected(true);

			dto.setDatabaseProductName(metadata.getDatabaseProductName());

			dto.setDatabaseProductVersion(metadata.getDatabaseProductVersion());

			dto.setDriverName(metadata.getDriverName());

			dto.setDriverVersion(metadata.getDriverVersion());

		} catch (Exception ex) {

			dto.setConnected(false);

			/*
			 * Do not expose complete exception information, credentials or JDBC
			 * configuration through REST.
			 */
			dto.setErrorMessage("Unable to connect to database.");

		}

		return dto;
	}

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Implementation of SystemInfoService (Spring @Service bean): reads application settings, JVM facts,
 *   heap usage and database connectivity at the moment of the call.
 *
 * HOW IT WORKS
 *   - @Value("${server.port:UNKNOWN}") injects configuration with a default after the colon.
 *   - ProcessHandle.current().pid() (Java 9+) gives the operating-system process id, useful to find
 *     the process in Task Manager / ps / kill.
 *   - ManagementFactory.getRuntimeMXBean().getUptime(): JVM uptime from the built-in JMX API.
 *   - getDatabaseInfo():
 *       * ObjectProvider<DataSource>.getIfUnique() finds the single DataSource without failing when
 *         there is none or several.
 *       * try-with-resources borrows one connection from the pool and ALWAYS returns it.
 *       * On failure, a generic message is returned and the real exception is not exposed.
 *
 * NOTE FOR SENIORS
 *   getDatabaseInfo() borrows a pooled connection on every call. That is cheap, but the endpoint should
 *   not be polled at a high rate; for health monitoring use /actuator/health, which also checks the
 *   database.
 */
