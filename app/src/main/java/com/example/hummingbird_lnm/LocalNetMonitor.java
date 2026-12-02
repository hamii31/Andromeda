package com.example.hummingbird_lnm;

import java.net.InterfaceAddress;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.List;
import java.util.Enumeration;

public final class LocalNetMonitor {

	public static List<String> findResponsiveHostsOnLocalNetworks() {
		List<String> responsiveHosts = new ArrayList<>();
		
		try {
			Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
			
			while(interfaces.hasMoreElements()) {
				NetworkInterface netInterface = interfaces.nextElement();
				
				if (!netInterface.isUp() || netInterface.isLoopback() || netInterface.isVirtual()) continue;
				if (!netInterface.getName().startsWith("wlan") && !netInterface.getName().startsWith("eth")) continue;
				
				for (InterfaceAddress interAddress : netInterface.getInterfaceAddresses()) {
					InetAddress address = interAddress.getAddress();
					
					if(!(address instanceof Inet4Address)) continue;
					
					int prefixLength = interAddress.getNetworkPrefixLength();
					
					if (prefixLength < 22 || prefixLength > 30) continue;
					
					for (String sweepedPrefix : sweepPrefixes(address, prefixLength)) {
						responsiveHosts.addAll(HostDiscovery.findResponsiveHosts(sweepedPrefix));
					}
					// String localIp = address.getHostAddress();
					// String subnetPrefix = localIp.substring(0, localIp.lastIndexOf('.') + 1);
					
					// responsiveHosts.addAll(HostDiscovery.findResponsiveHosts(subnetPrefix));
				}
			}
		} catch (SocketException ex) {
			// Return all results before the error
		}
		
		return responsiveHosts;
	}
	
	public static List<String> sweepPrefixes(InetAddress address, int prefixLength) {
		byte[] bytes = address.getAddress();
		int a = bytes[0] & 0xFF;
		int b = bytes[1] & 0xFF;
		int c = bytes[2] & 0xFF;
		
		List<String> result = new ArrayList<>();
		
		if (prefixLength >= 24) { 
	        result.add(a + "." + b + "." + c + ".");
			return result;
		}
		
		int blocks = 1 << (24 - prefixLength);
		int start = c & ~(blocks - 1);
		
		for(int t = start; t <= start + blocks - 1; t++) {
		    result.add(a + "." + b + "." + t + ".");
		}
		
		return result;
	}
} 