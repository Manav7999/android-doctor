package com.androiddoctor.app;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import java.net.InetSocketAddress;
import java.net.Socket;

public class NetworkDoctor {

    public static String runReport(Context context) {
        StringBuilder sb = new StringBuilder();
        try {
            ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo ni = cm != null ? cm.getActiveNetworkInfo() : null;
            if (ni == null || !ni.isConnected()) {
                return "Status: OFFLINE\n\nWi-Fi ya Mobile Data ON karo aur dobara check karo.";
            }

            sb.append("Status: CONNECTED (").append(ni.getTypeName()).append(")\n");
            if (ni.getSubtypeName() != null && ni.getSubtypeName().length() > 0) {
                sb.append("Network Type: ").append(ni.getSubtypeName()).append("\n");
            }

            if (ni.getType() == ConnectivityManager.TYPE_WIFI) {
                WifiManager wm = (WifiManager) context.getApplicationContext().getSystemService(Context.WIFI_SERVICE);
                WifiInfo wi = wm != null ? wm.getConnectionInfo() : null;
                if (wi != null) {
                    int rssi = wi.getRssi();
                    int speed = wi.getLinkSpeed();
                    sb.append("Wi-Fi Signal: ").append(rssi).append(" dBm (").append(signalQuality(rssi)).append(")\n");
                    sb.append("Link Speed: ").append(speed).append(" Mbps\n");
                    sb.append("Local IP: ").append(formatIp(wi.getIpAddress())).append("\n");
                }
            }

            // Real TCP latency tests
            long dnsPing = pingHost("8.8.8.8", 53, 2500);
            long cfPing = pingHost("1.1.1.1", 443, 2500);
            sb.append("\nLatency Check:\n");
            sb.append("• Google DNS (8.8.8.8): ").append(dnsPing >= 0 ? dnsPing + " ms" : "Timeout / Blocked").append("\n");
            sb.append("• Cloudflare (1.1.1.1): ").append(cfPing >= 0 ? cfPing + " ms" : "Timeout / Blocked").append("\n");

            sb.append("\nVerdict: ");
            if (dnsPing < 0 && cfPing < 0) {
                sb.append("Connected, lekin internet response nahi aa raha (router/SIM data issue).");
            } else {
                long best = (dnsPing >= 0 && cfPing >= 0) ? Math.min(dnsPing, cfPing) : Math.max(dnsPing, cfPing);
                if (best < 80) sb.append("Fast & Healthy Internet!");
                else if (best < 200) sb.append("Average Speed (normal browsing OK).");
                else sb.append("Slow Network (" + best + " ms). Wi-Fi ya SIM signal check karo.");
            }
        } catch (Throwable t) {
            sb.append("Network check error: ").append(t.getMessage());
        }
        return sb.toString();
    }

    private static long pingHost(String host, int port, int timeoutMs) {
        Socket socket = null;
        try {
            long start = System.currentTimeMillis();
            socket = new Socket();
            socket.connect(new InetSocketAddress(host, port), timeoutMs);
            return System.currentTimeMillis() - start;
        } catch (Throwable t) {
            return -1;
        } finally {
            try { if (socket != null) socket.close(); } catch (Exception ignored) {}
        }
    }

    private static String signalQuality(int rssi) {
        if (rssi >= -55) return "Excellent";
        if (rssi >= -67) return "Good";
        if (rssi >= -78) return "Fair";
        return "Weak";
    }

    private static String formatIp(int ip) {
        return (ip & 0xff) + "." + ((ip >> 8) & 0xff) + "." + ((ip >> 16) & 0xff) + "." + ((ip >> 24) & 0xff);
    }
}
