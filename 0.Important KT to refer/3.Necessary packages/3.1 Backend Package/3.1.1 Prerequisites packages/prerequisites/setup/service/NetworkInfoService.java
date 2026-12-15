package kw.kng.prerequisites.setup.service;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.List;

import kw.kng.prerequisites.setup.dto.HostInfoDto;
import kw.kng.prerequisites.setup.dto.NetworkInterfaceDto;

public interface NetworkInfoService {
	HostInfoDto getHostInfo() throws UnknownHostException, SocketException;

	List<NetworkInterfaceDto> getNetworkInterfaces() throws SocketException;

}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Contract for reading host and network-adapter information. Implemented by NetworkInfoServiceImpl
 *   and used by NetworkInfoRest.
 *
 * WHY THE METHODS DECLARE "throws"
 *   UnknownHostException and SocketException are CHECKED exceptions thrown by java.net when the host
 *   name cannot be resolved or the adapters cannot be read. Declaring them makes callers aware that
 *   these calls can fail.
 */
