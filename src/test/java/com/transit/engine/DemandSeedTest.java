package com.transit.engine;

import com.transit.model.TestMaps;
import com.transit.settings.Settings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DemandSeedTest {
    @Test
    void changingOnlyUberCountKeepsTheSameCustomerRequests() {
        var map = TestMaps.defaultCity();
        var base = Settings.defaults();
        var fleet = new Settings.Fleet(base.fleet().busesPerLine(), base.fleet().busCapacity(), 0,
                base.fleet().uberDispatch());
        var without = new Settings(base.seed(), base.city(), fleet, base.customers(), base.fares(),
                base.ticksPerSecond(), base.workerThreads());
        var first = new Simulation(map, base).spawner();
        var second = new Simulation(map, without).spawner();
        int oneHour = 60 * com.transit.model.Time.TICKS_PER_SIM_MINUTE;
        for (int tick = 1; tick <= oneHour; tick++) {
            assertEquals(first.nextTrips(), second.nextTrips(), "Tick " + tick);
        }
    }
}
