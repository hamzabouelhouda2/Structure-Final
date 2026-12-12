package com.transit.trip;

import com.transit.model.CityMap;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Zone calculée une fois pour la carte et le tableau de bord. */
public record ServiceArea(int stop, int minutes, Set<Integer> intersections) {
    public static final int DEFAULT_MINUTES = 10;

    public ServiceArea {
        intersections = Set.copyOf(intersections);
    }

    /** En cas d'égalité, choisit le plus petit identifiant d'arrêt. */
    public static ServiceArea aroundBusiestStop(CityMap map, int minutes) {
        var ids = map.intersectionIds();
        int stop = -1, maxLines = 0;
        for (int id : ids) {
            int lines = map.linesAt(id).size();
            if (lines > maxLines) {
                stop = id;
                maxLines = lines;
            }
        }
        if (stop == -1) {
            return new ServiceArea(-1, minutes, Set.of());
        }
        int[] distances = distancesFrom(map, stop);
        Set<Integer> zone = new HashSet<>();
        for (int id : ids) {
            if (distances[id] >= 0 && distances[id] <= minutes) {
                zone.add(id);
            }
        }
        return new ServiceArea(stop, minutes, zone);
    }

    /** Distance en tronçons, ou -1 pour un nœud inaccessible. */
    public static int[] distancesFrom(CityMap map, int start) {
        int[] distances = new int[map.nodeCount()];
        Arrays.fill(distances, -1);
        distances[start] = 0;
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.addLast(start);
        while (!queue.isEmpty()) {
            int current = queue.removeFirst();
            for (int next : map.neighbors(current)) {
                if (distances[next] == -1) {
                    distances[next] = distances[current] + 1;
                    queue.addLast(next);
                }
            }
        }
        return distances;
    }
}
