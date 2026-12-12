package com.transit.trip;

import com.transit.model.TestMaps;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ServiceAreaTest {
    @Test
    void distancesIncludeRoadPoints() {
        assertArrayEquals(new int[]{0, 1, 2, 3, 3}, ServiceArea.distancesFrom(TestMaps.street(), 0));
    }

    @Test
    void zeroMinutesIncludesOnlyTheTransferStop() {
        assertEquals(new ServiceArea(2, 0, Set.of(2)), ServiceArea.aroundBusiestStop(TestMaps.cross(), 0));
    }

    @Test
    void zoneExcludesRoadPointsAndIncludesTheBoundary() {
        assertEquals(Set.of(0, 2), ServiceArea.aroundBusiestStop(TestMaps.street(), 2).intersections());
    }
}
