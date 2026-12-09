package dev.telecomcraft.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PhoneMessages {
    public record Entry(String sender, String body, String time) {}
    private static final List<Entry> ENTRIES = new ArrayList<>();
    private PhoneMessages() {}
    public static synchronized void add(String sender, String body, String time) {
        ENTRIES.add(new Entry(sender, body, time));
        while (ENTRIES.size() > 30) ENTRIES.remove(0);
    }
    public static synchronized List<Entry> latest(int max) {
        int start = Math.max(0, ENTRIES.size() - max);
        return Collections.unmodifiableList(new ArrayList<>(ENTRIES.subList(start, ENTRIES.size())));
    }
    public static synchronized void clear() { ENTRIES.clear(); }
}
