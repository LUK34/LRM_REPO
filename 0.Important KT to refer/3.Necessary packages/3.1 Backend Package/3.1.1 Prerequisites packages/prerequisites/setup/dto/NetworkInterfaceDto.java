package kw.kng.prerequisites.setup.dto;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class NetworkInterfaceDto {

    private String name;
    private String displayName;

    private boolean up;
    private boolean loopback;
    private boolean virtual;
    private boolean pointToPoint;

    private int mtu;

    private String macAddress;

    private List<String> ipAddresses = new ArrayList<String>();

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Describes one network adapter of the server (Ethernet, Wi-Fi, loopback, VPN ...). Part of
 *   HostInfoDto and returned as a list by GET /api/prerequisites/network/interfaces.
 *
 * FIELDS
 *   name / displayName   system name (eth0) and human-readable name
 *   up                   the adapter is active
 *   loopback             the local-only adapter (127.0.0.1 / ::1)
 *   virtual              a sub-interface of another adapter
 *   pointToPoint         for example some VPN tunnels
 *   mtu                  largest packet size in bytes
 *   macAddress           hardware address formatted as AA-BB-CC-DD-EE-FF (null when not available)
 *   ipAddresses          every IPv4 and IPv6 address assigned to the adapter
 *
 * FILLED BY
 *   NetworkInfoServiceImpl.getNetworkInterfaces().
 */
