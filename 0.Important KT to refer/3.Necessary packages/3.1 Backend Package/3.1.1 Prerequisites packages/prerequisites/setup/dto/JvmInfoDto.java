package kw.kng.prerequisites.setup.dto;

import lombok.Data;

@Data
public class JvmInfoDto {

    private String javaVersion;
    private String javaVendor;
    private String javaHome;

    private String vmName;
    private String vmVendor;
    private String vmVersion;

    private long uptimeMilliseconds;

    private int availableProcessors;
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   DTO returned by GET /api/prerequisites/system/jvm: Java version, vendor and home folder, JVM name,
 *   vendor and version, JVM uptime in milliseconds and available processors.
 *
 * NOTES
 *   - uptimeMilliseconds is a primitive long: never null, 0 by default.
 *   - The values are the same ones JvmChecker writes to the log at startup, but read at request time.
 *
 * FILLED BY
 *   SystemInfoServiceImpl.getJvmInfo().
 */
