package kw.kng.prerequisites.setup.dto;

import lombok.Data;

@Data
public class MemoryInfoDto {

    private long maxMemoryBytes;
    private long totalMemoryBytes;
    private long freeMemoryBytes;
    private long usedMemoryBytes;

    private long maxMemoryMb;
    private long totalMemoryMb;
    private long freeMemoryMb;
    private long usedMemoryMb;
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   DTO returned by GET /api/prerequisites/system/memory: JVM heap usage, both in bytes (exact) and
 *   in MB (rounded down, easy to read).
 *
 * FIELD MEANING
 *   max   = the largest heap the JVM may use (-Xmx)
 *   total = heap currently reserved from the operating system
 *   free  = reserved but unused part of total
 *   used  = total - free
 *
 * NOTE
 *   Memory values change constantly (garbage collection), so two calls a second apart differ.
 *   For monitoring over time, Spring Boot Actuator metrics (jvm.memory.used ...) are a better fit.
 *
 * FILLED BY
 *   SystemInfoServiceImpl.getMemoryInfo().
 */
