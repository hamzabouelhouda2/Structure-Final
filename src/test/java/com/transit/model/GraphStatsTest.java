package com.transit.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GraphStatsTest {
    @Test
    void roadPointIsExcludedFromTheAverage() {
        assertEquals(new CityMap.GraphStats(1.5, 2, 3, 3), TestMaps.street().graphStats());
    }
}
