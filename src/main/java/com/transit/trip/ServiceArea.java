package com.transit.trip;

import com.transit.model.CityMap;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;

/** Zone calculée une fois au lancement. */
public record ServiceArea(int stop, int minutes, int intersectionCount) {
    public static final int DEFAULT_MINUTES = 10;

    /** En cas d'égalité, choisit le plus petit identifiant d'arrêt. */
    public static ServiceArea aroundBusiestStop(CityMap map, int minutes) {
        List<Integer> ids = map.intersectionIds();
        int stop = -1;
        int maxLines = 0;
        for (int id : ids) {
            int lines = map.linesAt(id).size();
            if (lines > maxLines) {
                stop = id;
                maxLines = lines;
            }
        }
        if (stop == -1) {
            return new ServiceArea(-1, minutes, 0);
        }
        int[] distances = distancesFrom(map, stop);
        int count = 0;
        for (int id : ids) {
            if (distances[id] >= 0 && distances[id] <= minutes) {
                count++;
            }
        }
        return new ServiceArea(stop, minutes, count);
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
