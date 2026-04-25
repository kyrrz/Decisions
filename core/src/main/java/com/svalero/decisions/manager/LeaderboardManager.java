package com.svalero.decisions.manager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Guarda y recupera los mejores tiempos usando Preferences de LibGDX.
 * Los datos persisten entre sesiones sin base de datos externa.
 *
 * Formato interno:
 *   entry_0_name  = "Gojo"
 *   entry_0_time  = 134.52   (segundos en float)
 *   entry_count   = 1
 */
public class LeaderboardManager {

    private static LeaderboardManager instance;

    private static final String PREFS_NAME  = "decisions_leaderboard";
    private static final String KEY_COUNT   = "entry_count";
    private static final int    MAX_ENTRIES = 10;

    public static class Entry {
        public final String name;
        public final float  time;

        public Entry(String name, float time) {
            this.name = name;
            this.time = time;
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    private LeaderboardManager() {
        load();
    }

    public static LeaderboardManager getInstance() {
        if (instance == null) instance = new LeaderboardManager();
        return instance;
    }

    public int addEntry(String name, float time) {
        String safeName = (name == null || name.trim().isEmpty()) ? "Anonimo" : name.trim();
        entries.add(new Entry(safeName, time));
        sort();
        if (entries.size() > MAX_ENTRIES) entries.remove(entries.size() - 1);
        save();
        return getRank(safeName, time);
    }

    public int getRank(String name, float time) {
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i).name.equals(name) && entries.get(i).time == time) return i;
        }
        return -1;
    }

    public List<Entry> getEntries() { return Collections.unmodifiableList(entries); }

    public boolean isTopTen(float time) {
        if (entries.size() < MAX_ENTRIES) return true;
        return time < entries.get(entries.size() - 1).time;
    }

    private void save() {
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        prefs.putInteger(KEY_COUNT, entries.size());
        for (int i = 0; i < entries.size(); i++) {
            prefs.putString("entry_" + i + "_name", entries.get(i).name);
            prefs.putFloat ("entry_" + i + "_time", entries.get(i).time);
        }
        prefs.flush();
    }

    private void load() {
        entries.clear();
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        int count = prefs.getInteger(KEY_COUNT, 0);
        for (int i = 0; i < count; i++) {
            String name = prefs.getString("entry_" + i + "_name", "???");
            float  time = prefs.getFloat ("entry_" + i + "_time", 0f);
            entries.add(new Entry(name, time));
        }
        sort();
    }

    public void clearAll() {
        entries.clear();
        Preferences prefs = Gdx.app.getPreferences(PREFS_NAME);
        prefs.clear();
        prefs.flush();
    }

    private void sort() {
        Collections.sort(entries, new Comparator<Entry>() {
            @Override public int compare(Entry a, Entry b) {
                return Float.compare(a.time, b.time);  // menor tiempo = mejor
            }
        });
    }
}
