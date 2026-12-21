package com.transit.trip;

import com.transit.model.CityMap;
import com.transit.model.TestMaps;
import com.transit.settings.Settings;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Q7 : temps de 10 000 appels sans et avec le cache. Lancer ce main dans IntelliJ ; le temps dépend de la machine. */
public class RouteCacheBenchmark {
    private static final int CALLS = 10_000;
    private static final int WARMUP = 2_000;
    private static final int SEED = 42;

    public static void main(String[] args) {
        CityMap map = TestMaps.defaultCity();
        int transferMinutes = Settings.defaults().customers().transferMinutes();
        List<Integer> stops = new ArrayList<>();
        for (int node = 0; node < map.nodeCount(); node++) {
            if (map.isStop(node)) {
                stops.add(node);
            }
        }
        Random random = new Random(SEED);
        int[] from = new int[CALLS], to = new int[CALLS];
        for (int i = 0; i < CALLS; i++) {
            from[i] = stops.get(random.nextInt(stops.size()));
            to[i] = stops.get(random.nextInt(stops.size()));
        }

        Set<String> distinctPairs = new HashSet<>();
        for (int i = 0; i < CALLS; i++) {
            if (from[i] != to[i]) {
                distinctPairs.add(from[i] + "->" + to[i]);
            }
        }

        TripPlanner withoutCache = new TripPlanner(map, transferMinutes);
        for (int i = 0; i < WARMUP; i++) {
            withoutCache.findByBus(from[i], to[i]);
        }
        long start = System.nanoTime();
        for (int i = 0; i < CALLS; i++) {
            if (from[i] != to[i]) {
                withoutCache.findByBus(from[i], to[i]);
            }
        }
        long middle = System.nanoTime();
        TripPlanner withCache = new TripPlanner(map, transferMinutes);
        for (int i = 0; i < CALLS; i++) {
            withCache.planByBus(from[i], to[i]);
        }
        long end = System.nanoTime();
        System.out.printf("%d arrêts, %d appels, %d paires différentes : sans cache %.1f ms, avec cache %.1f ms%n",
                stops.size(), CALLS, distinctPairs.size(), (middle - start) / 1e6, (end - middle) / 1e6);
    }
}
