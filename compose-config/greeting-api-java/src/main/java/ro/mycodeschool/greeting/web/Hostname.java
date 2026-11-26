package ro.mycodeschool.greeting.web;

import java.net.InetAddress;
import java.net.UnknownHostException;

public final class Hostname {

    private Hostname() {
    }

    public static String get() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException exception) {
            return "unknown";
        }
    }
}
