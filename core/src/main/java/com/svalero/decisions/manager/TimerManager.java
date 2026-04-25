package com.svalero.decisions.manager;

public class TimerManager {

    private static TimerManager instance;

    private float   elapsed   = 0f;
    private boolean running   = false;
    private boolean finished  = false;

    private TimerManager() {}

    public static TimerManager getInstance() {
        if (instance == null) instance = new TimerManager();
        return instance;
    }

    public void start() {
        elapsed  = 0f;
        running  = true;
        finished = false;
    }

    public void stop() {
        running  = false;
        finished = true;
    }

    public void reset() {
        elapsed  = 0f;
        running  = false;
        finished = false;
    }

    public void update(float delta) {
        if (running) elapsed += delta;
    }


    public float   getElapsed()   { return elapsed; }
    public boolean isRunning()    { return running; }
    public boolean isFinished()   { return finished; }

    public String getFormatted() {
        return formatTime(elapsed);
    }

    public static String formatTime(float seconds) {
        int min  = (int) (seconds / 60);
        int sec  = (int) (seconds % 60);
        int cent = (int) ((seconds - (int) seconds) * 100);
        return String.format("%02d:%02d.%02d", min, sec, cent);
    }
}
