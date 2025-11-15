package com.pomodoro.model;

public class TimerModel {

    public enum State { WORK, SHORT_BREAK, LONG_BREAK }

    // Defaults per the spec
    private int workMinutes = 1;
    private int shortBreakMinutes = 5;
    private int longBreakMinutes = 20;
    private int longBreakEvery = 4; // after 4 work sessions

    private State state = State.WORK;
    private int remainingSeconds;      // countdown
    private int totalSecondsThisPhase; // used for progress calculation
    private int completedWorkSessions = 0;
    private boolean running = false;
    private boolean autoStartNext = true;

    public TimerModel() {
        loadPhaseDurations(State.WORK);
    }

    // ---------- Phase control ----------
    private void loadPhaseDurations(State s) {
        int mins = switch (s) {
            case WORK -> workMinutes;
            case SHORT_BREAK -> shortBreakMinutes;
            case LONG_BREAK -> longBreakMinutes;
        };
        this.state = s;
        this.totalSecondsThisPhase = mins * 60;
        this.remainingSeconds = this.totalSecondsThisPhase;
    }

    /** Called once per second while running */
    public void tickOneSecond() {
        if (!running) return;
        if (remainingSeconds > 0) {
            remainingSeconds--;
        }
    }

    /** Move to the next appropriate phase when a phase ends */
    public void nextState() {
        if (state == State.WORK) {
            completedWorkSessions++;
            if (completedWorkSessions % longBreakEvery == 0) {
                loadPhaseDurations(State.LONG_BREAK);
            } else {
                loadPhaseDurations(State.SHORT_BREAK);
            }
        } else {
            loadPhaseDurations(State.WORK);
        }
    }

    // ---------- Session control ----------
    public void start() { running = true; }
    public void pause() { running = false; }

    /** Resets current phase to its full duration (does not change state) */
    public void reset() {
        loadPhaseDurations(state);
        running = false;
    }

    // ---------- Accessors ----------
    public State getState() { return state; }
    public int getRemainingSeconds() { return remainingSeconds; }
    public int getTotalSecondsThisPhase() { return totalSecondsThisPhase; }
    public boolean isRunning() { return running; }
    public int getCompletedWorkSessions() { return completedWorkSessions; }

    // ---------- Config (for future T9 settings UI) ----------
    public void setWorkMinutes(int m) { workMinutes = clamp(m, 1, 180); }
    public void setShortBreakMinutes(int m) { shortBreakMinutes = clamp(m, 1, 60); }
    public void setLongBreakMinutes(int m) { longBreakMinutes = clamp(m, 1, 120); }
    public void setLongBreakEvery(int n) { longBreakEvery = clamp(n, 1, 12); }

    public int getWorkMinutes() { return workMinutes; }
    public int getShortBreakMinutes() { return shortBreakMinutes; }
    public int getLongBreakMinutes() { return longBreakMinutes; }
    public int getLongBreakEvery() { return longBreakEvery; }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
    // getters/setters
    public boolean isAutoStartNext() { return autoStartNext; }
    public void setAutoStartNext(boolean v) { autoStartNext = v; }
}