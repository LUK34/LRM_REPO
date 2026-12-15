package kw.kng.prerequisites.setup.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class HostInfoDto {

    private String hostName;
    private String canonicalHostName;
    private String primaryIpAddress;

    private String osName;
    private String osVersion;
    private String osArchitecture;

    private String javaVersion;
    private String javaVendor;

    private String userName;
    private String workingDirectory;

    private int availableProcessors;

    private List<NetworkInterfaceDto> networkInterfaces =
            new ArrayList<NetworkInterfaceDto>();

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   DTO returned by GET /api/prerequisites/network/host: host name and IP, operating system, Java
 *   version, the OS user, working directory, CPU count and every network interface.
 *
 * NOTES
 *   - networkInterfaces is initialised with a new ArrayList, so it is an empty list rather than null
 *     when nothing is set (callers do not need a null check).
 *   - The list holds NetworkInterfaceDto objects (one per network adapter).
 *
 * SECURITY
 *   This is detailed infrastructure information (IP and MAC addresses, user name, folders). The REST
 *   endpoint is disabled by default (kng.prerequisites.diagnostics.rest.enabled=false) and must be
 *   restricted to administrators when enabled.
 *
 * FILLED BY
 *   NetworkInfoServiceImpl.getHostInfo().
 */
