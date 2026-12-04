package br.com.cafecomdadosegatos.tvdeofertas;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;

import java.net.Inet4Address;
import java.net.InetAddress;

final class LanAddress {
    final Network network;
    final Inet4Address address;
    final int prefix;

    private LanAddress(Network network, Inet4Address address, int prefix) {
        this.network = network;
        this.address = address;
        this.prefix = prefix;
    }

    static LanAddress find(Context context) {
        ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
        if (manager == null) return null;
        Network active = manager.getActiveNetwork();
        LanAddress preferred = onNetwork(manager, active);
        if (preferred != null) return preferred;
        for (Network network : manager.getAllNetworks()) {
            LanAddress candidate = onNetwork(manager, network);
            if (candidate != null) return candidate;
        }
        return null;
    }

    private static LanAddress onNetwork(ConnectivityManager manager, Network network) {
        if (network == null) return null;
        NetworkCapabilities caps = manager.getNetworkCapabilities(network);
        if (caps == null || caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
                || !(caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
                || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET))) return null;
        LinkProperties properties = manager.getLinkProperties(network);
        if (properties == null) return null;
        for (LinkAddress link : properties.getLinkAddresses()) {
            InetAddress host = link.getAddress();
            if (host instanceof Inet4Address && host.isSiteLocalAddress()
                    && link.getPrefixLength() >= 8 && link.getPrefixLength() < 32) {
                return new LanAddress(network, (Inet4Address) host, link.getPrefixLength());
            }
        }
        return null;
    }

    boolean stillAvailable(Context context) {
        ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
        LanAddress now = manager == null ? null : onNetwork(manager, network);
        return now != null && address.equals(now.address) && prefix == now.prefix;
    }

    boolean permits(InetAddress peer) {
        if (!(peer instanceof Inet4Address) || !peer.isSiteLocalAddress()) return false;
        int mask = -1 << (32 - prefix);
        return (number(peer) & mask) == (number(address) & mask);
    }

    private static int number(InetAddress host) {
        int value = 0;
        for (byte octet : host.getAddress()) value = (value << 8) | (octet & 255);
        return value;
    }
}
