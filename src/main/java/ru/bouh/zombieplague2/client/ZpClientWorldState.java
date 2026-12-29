package ru.bouh.zombieplague2.client;

/**
 * 1.7.10 ru.BouH_.gameplay.client.ClientHandler static fields filled by PacketDay
 * (day counter and the server's night7 switch used by is7Night on the client).
 */
public final class ZpClientWorldState {
    public static int day;
    public static boolean is7nightEnabled;

    private ZpClientWorldState() {
    }
}
