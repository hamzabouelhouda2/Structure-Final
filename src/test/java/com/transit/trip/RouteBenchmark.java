package com.transit.trip;

import com.transit.model.TestMaps;
import java.util.Random;

/** Lancer ce main dans IntelliJ. Le temps dépend de la machine, aucun seuil dans les tests. */
public class RouteBenchmark {
    private static final int ROUTES = 1000;
    private static final int WARMUP = 200;
    private static final int SEED = 42;

    public static void main(String[] args) {
        var map = TestMaps.defaultCity();
        var random = new Random(SEED);
        int[] from = new int[ROUTES], to = new int[ROUTES];
        for (int i = 0; i < ROUTES; i++) {
            from[i] = random.nextInt(map.nodeCount());
            to[i] = random.nextInt(map.nodeCount());
            if (i < WARMUP) {
                Roads.bfsRoute(map, from[i], to[i]);
                Roads.dijkstraRoute(map, from[i], to[i]);
            }
        }
        int[] lengths = new int[ROUTES];
        long start = System.nanoTime();
        for (int i = 0; i < ROUTES; i++) {
            lengths[i] = Roads.bfsRoute(map, from[i], to[i]).size();
        }
        long middle = System.nanoTime();
        for (int i = 0; i < ROUTES; i++) {
            if (Roads.dijkstraRoute(map, from[i], to[i]).size() != lengths[i]) {
                throw new AssertionError("Longueurs différentes au trajet " + i);
            }
        }
        long end = System.nanoTime();
        System.out.printf("%d routes, BFS %.2f ms, Dijkstra %.2f ms%n",
                ROUTES, (middle - start) / 1e6, (end - middle) / 1e6);
    }
}
