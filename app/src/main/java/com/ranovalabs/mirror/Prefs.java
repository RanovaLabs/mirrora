package com.ranovalabs.mirror;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

/** The user's settings and a little bookkeeping, in one SharedPreferences file. */
final class Prefs {

    private static final String FILE = "settings";
    private static final String NAME = "receiver_name";
    private static final String ASK = "ask_before_connect";
    private static final String FILL = "fill_screen";
    private static final String ALLOWED = "allowed_devices";
    private static final String SESSIONS = "completed_sessions";
    private static final String RATE_DONE = "rate_prompt_done";

    /** Sessions after which we ask, once, for a rating. */
    static final int RATE_AFTER_SESSIONS = 3;

    private final SharedPreferences prefs;

    Prefs(Context context) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    /** The name chosen in Settings, or null to use the TV's own device name. */
    String receiverName() {
        String name = prefs.getString(NAME, null);
        return name == null || name.trim().isEmpty() ? null : name.trim();
    }

    void setReceiverName(String name) {
        prefs.edit().putString(NAME, name == null ? null : name.trim()).apply();
    }

    boolean askBeforeConnect() {
        return prefs.getBoolean(ASK, false);
    }

    void setAskBeforeConnect(boolean ask) {
        prefs.edit().putBoolean(ASK, ask).apply();
    }

    boolean fillScreen() {
        return prefs.getBoolean(FILL, false);
    }

    void setFillScreen(boolean fill) {
        prefs.edit().putBoolean(FILL, fill).apply();
    }

    Set<String> allowedDevices() {
        return new HashSet<>(prefs.getStringSet(ALLOWED, new HashSet<>()));
    }

    void allowDevice(String deviceId) {
        Set<String> ids = allowedDevices();
        ids.add(deviceId);
        prefs.edit().putStringSet(ALLOWED, ids).apply();
    }

    void forgetAllowedDevices() {
        prefs.edit().remove(ALLOWED).apply();
    }

    void countCompletedSession() {
        prefs.edit().putInt(SESSIONS, prefs.getInt(SESSIONS, 0) + 1).apply();
    }

    boolean shouldAskForRating() {
        return !prefs.getBoolean(RATE_DONE, false) && prefs.getInt(SESSIONS, 0) >= RATE_AFTER_SESSIONS;
    }

    void ratingPromptDone() {
        prefs.edit().putBoolean(RATE_DONE, true).apply();
    }
}
