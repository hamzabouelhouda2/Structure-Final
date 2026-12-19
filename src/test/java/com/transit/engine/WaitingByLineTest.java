package com.transit.engine;

import com.transit.agent.CustomerView;
import com.transit.model.Time;
import com.transit.model.TestMaps;
import com.transit.settings.Settings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Q2 : le comptage des clients en attente, ligne par ligne. */
class WaitingByLineTest {

    private static final int SIMULATED_MINUTES = 60;

    private Snapshot snapshotAfterAnHour() {
        Simulation simulation = new Simulation(TestMaps.defaultCity(), Settings.defaults());
        for (int i = 0; i < SIMULATED_MINUTES * Time.TICKS_PER_SIM_MINUTE; i++) {
            simulation.tick();
        }
        return simulation.snapshot();
    }

    @Test
    void theCountsAddUpToEveryCustomerWaitingForABus() {
        Snapshot snapshot = snapshotAfterAnHour();
        long waitingForABus = snapshot.waiting().stream()
                .filter(c -> c.mode() == CustomerView.Mode.BUS).count();
        int counted = snapshot.waitingByLine().values().stream().mapToInt(Integer::intValue).sum();
        assertEquals(waitingForABus, counted);
    }

    @Test
    void customersWaitingForAnUberAreNotCounted() {
        assertFalse(snapshotAfterAnHour().waitingByLine().containsKey(0));
    }

    @Test
    void theTableCannotBeChangedByTheInterface() {
        Snapshot snapshot = snapshotAfterAnHour();
        assertThrows(UnsupportedOperationException.class, () -> snapshot.waitingByLine().put(1, 1));
    }
}
