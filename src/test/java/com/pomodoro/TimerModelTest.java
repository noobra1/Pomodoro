package com.pomodoro;

import com.pomodoro.model.TimerModel;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TimerModelTest {

    @Test
    void initialState_usesConfiguredWorkMinutes() {
        TimerModel m = new TimerModel();
        // Be explicit; don't assume defaults
        m.setWorkMinutes(25);
        m.reset(); // apply to current phase
        assertEquals(TimerModel.State.WORK, m.getState());
        assertEquals(25 * 60, m.getTotalSecondsThisPhase());
        assertEquals(m.getTotalSecondsThisPhase(), m.getRemainingSeconds());
    }

    @Test
    void tickOnlyWhenRunning() {
        TimerModel m = new TimerModel();
        m.setWorkMinutes(10);
        m.reset();
        int start = m.getRemainingSeconds();

        m.tickOneSecond(); // paused
        assertEquals(start, m.getRemainingSeconds());

        m.start();
        m.tickOneSecond();
        assertEquals(start - 1, m.getRemainingSeconds());

        m.pause();
        m.tickOneSecond();
        assertEquals(start - 1, m.getRemainingSeconds());
    }

    @Test
    void nextState_cyclesWorkShortBreakWork() {
        TimerModel m = new TimerModel();
        m.setWorkMinutes(5);
        m.setShortBreakMinutes(1);
        m.reset();

        assertEquals(TimerModel.State.WORK, m.getState());
        m.nextState();
        assertEquals(TimerModel.State.SHORT_BREAK, m.getState());
        m.nextState();
        assertEquals(TimerModel.State.WORK, m.getState());
    }

    @Test
    void longBreakAfterEveryNWorks() {
        TimerModel m = new TimerModel();
        m.setWorkMinutes(1);
        m.setShortBreakMinutes(1);
        m.setLongBreakMinutes(1);
        m.setLongBreakEvery(4);
        m.reset();

        for (int i = 1; i <= 4; i++) {
            assertEquals(TimerModel.State.WORK, m.getState());
            m.nextState(); // to break
            assertEquals(i < 4 ? TimerModel.State.SHORT_BREAK : TimerModel.State.LONG_BREAK, m.getState());
            m.nextState(); // back to work
        }
    }

    @Test
    void resetRestoresFullTimeAndStopsRunning() {
        TimerModel m = new TimerModel();
        m.setWorkMinutes(2);
        m.reset();
        m.start();
        m.tickOneSecond();
        assertTrue(m.getRemainingSeconds() < m.getTotalSecondsThisPhase());

        m.reset();
        assertEquals(m.getTotalSecondsThisPhase(), m.getRemainingSeconds());
        assertFalse(m.isRunning());
        assertEquals(TimerModel.State.WORK, m.getState());
    }

    @Test
    void settersClampToSaneRanges() {
        TimerModel m = new TimerModel();
        m.setWorkMinutes(0);          // clamp up
        m.setShortBreakMinutes(1000); // clamp down
        m.setLongBreakMinutes(-5);
        m.setLongBreakEvery(0);

        assertTrue(m.getWorkMinutes() >= 1);
        assertTrue(m.getShortBreakMinutes() <= 60);
        assertTrue(m.getLongBreakMinutes() >= 1);
        assertTrue(m.getLongBreakEvery() >= 1);
    }

    @Test
    void autoStartFlag_isStored() {
        TimerModel m = new TimerModel();
        m.setAutoStartNext(false);
        assertFalse(m.isAutoStartNext());
        m.setAutoStartNext(true);
        assertTrue(m.isAutoStartNext());
        // Auto-start behavior is handled in the controller, not the model.
    }
}