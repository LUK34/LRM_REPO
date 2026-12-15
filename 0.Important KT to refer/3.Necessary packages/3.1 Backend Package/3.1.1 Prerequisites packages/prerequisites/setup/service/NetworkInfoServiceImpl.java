package kw.kng.prerequisites.setup.service;

import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

import org.springframework.stereotype.Service;

import kw.kng.prerequisites.setup.dto.HostInfoDto;
import kw.kng.prerequisites.setup.dto.NetworkInterfaceDto;

@Service
public class NetworkInfoServiceImpl implements NetworkInfoService {

	@Override
	public HostInfoDto getHostInfo() throws UnknownHostException, SocketException {

		HostInfoDto dto = new HostInfoDto();

		InetAddress localHost = InetAddress.getLocalHost();

		dto.setHostName(localHost.getHostName());
		dto.setCanonicalHostName(localHost.getCanonicalHostName());
		dto.setPrimaryIpAddress(localHost.getHostAddress());

		/*
		 * Operating system information
		 */
		dto.setOsName(System.getProperty("os.name"));
		dto.setOsVersion(System.getProperty("os.version"));
		dto.setOsArchitecture(System.getProperty("os.arch"));

		/*
		 * Java runtime information
		 */
		dto.setJavaVersion(System.getProperty("java.version"));
		dto.setJavaVendor(System.getProperty("java.vendor"));

		/*
		 * Runtime information
		 */
		dto.setUserName(System.getProperty("user.name"));
		dto.setWorkingDirectory(System.getProperty("user.dir"));

		dto.setAvailableProcessors(Runtime.getRuntime().availableProcessors());

		/*
		 * Get all network adapters.
		 */
		dto.setNetworkInterfaces(getNetworkInterfaces());

		return dto;
	}

	@Override
	public List<NetworkInterfaceDto> getNetworkInterfaces() throws SocketException {

		List<NetworkInterfaceDto> result = new ArrayList<NetworkInterfaceDto>();

		Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

		if (interfaces == null) {
			return result;
		}

		for (NetworkInterface networkInterface : Collections.list(interfaces)) {

			NetworkInterfaceDto dto = new NetworkInterfaceDto();

			dto.setName(networkInterface.getName());
			dto.setDisplayName(networkInterface.getDisplayName());

			dto.setUp(networkInterface.isUp());
			dto.setLoopback(networkInterface.isLoopback());
			dto.setVirtual(networkInterface.isVirtual());
			dto.setPointToPoint(networkInterface.isPointToPoint());

			dto.setMtu(networkInterface.getMTU());

			/*
			 * MAC address
			 */
			dto.setMacAddress(formatMacAddress(networkInterface.getHardwareAddress()));

			/*
			 * IPv4 + IPv6 addresses assigned to this interface.
			 */
			List<String> addresses = new ArrayList<String>();

			Enumeration<InetAddress> inetAddresses = networkInterface.getInetAddresses();

			while (inetAddresses.hasMoreElements()) {

				InetAddress address = inetAddresses.nextElement();

				addresses.add(address.getHostAddress());
			}

			dto.setIpAddresses(addresses);

			result.add(dto);
		}

		return result;
	}

	private String formatMacAddress(byte[] macAddress) {

		if (macAddress == null || macAddress.length == 0) {
			return null;
		}

		StringBuilder builder = new StringBuilder();

		for (int i = 0; i < macAddress.length; i++) {

			if (i > 0) {
				builder.append("-");
			}

			builder.append(String.format("%02X", macAddress[i] & 0xFF));
		}

		return builder.toString();
	}
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Implementation of NetworkInfoService (Spring @Service bean). Collects host, OS, Java and network
 *   adapter details using only the JDK (java.net), no extra libraries.
 *
 * HOW IT WORKS
 *   - InetAddress.getLocalHost() returns this machine's name and primary IP address.
 *     getCanonicalHostName() asks DNS for the fully qualified name and can be slow on badly configured
 *     networks.
 *   - NetworkInterface.getNetworkInterfaces() returns an Enumeration (an old Java iterator type);
 *     Collections.list(...) converts it to a List so a for-each loop can be used.
 *   - getHardwareAddress() returns the MAC address as bytes, or null (for example for loopback).
 *     formatMacAddress() turns each byte into two hex digits: String.format("%02X", b & 0xFF).
 *     The "& 0xFF" is needed because Java bytes are signed (-128..127); masking gives 0..255.
 *   - Every IPv4 and IPv6 address of an adapter is collected with getInetAddresses().
 *
 * NOTES FOR DEVELOPERS
 *   - "new ArrayList<NetworkInterfaceDto>()" could be written "new ArrayList<>()" (diamond operator).
 *   - Results reflect the moment of the call; adapters can change (VPN connect / disconnect).
 */
