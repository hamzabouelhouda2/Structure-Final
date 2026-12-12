package com.transit.trip;

import com.transit.graph.ShortestPath;
import com.transit.graph.ShortestPath.Step;
import com.transit.model.CityMap;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

/**
 * Rouler sur le réseau routier (les Uber). Chaque tronçon coûte une minute simulée.
 */
public final class Roads {

    private Roads() {
    }

    // FAIT Q14 (★★★) : trouver la route par un parcours en largeur (BFS) au lieu de Dijkstra — voir docs/QUESTIONS.md
    /** @return les nœuds de {@code from} à {@code to}, les deux inclus (le réseau est connexe) */
    public static List<Integer> fastestRoute(CityMap map, int from, int to) {
        return bfsRoute(map, from, to);
    }

    /** Chaque tronçon coûte une minute. Le premier chemin trouvé en largeur est donc optimal. */
    static List<Integer> bfsRoute(CityMap map, int from, int to) {
        int[] previous = new int[map.nodeCount()];
        Arrays.fill(previous, -1);
        previous[from] = from;
        ArrayDeque<Integer> queue = new ArrayDeque<>();
        queue.addLast(from);
        while (!queue.isEmpty()) {
            int current = queue.removeFirst();
            if (current == to) {
                List<Integer> route = new ArrayList<>();
                for (int id = to; id != from; id = previous[id]) {
                    route.add(id);
                }
                route.add(from);
                Collections.reverse(route);
                return route;
            }
            for (int next : map.neighbors(current)) {
                if (previous[next] == -1) {
                    previous[next] = current;
                    queue.addLast(next);
                }
            }
        }
        throw new java.util.NoSuchElementException("Aucune route entre " + from + " et " + to);
    }

    /** Version initiale conservée pour comparer les longueurs et mesurer les temps. */
    static List<Integer> dijkstraRoute(CityMap map, int from, int to) {
        return ShortestPath.find(List.of(from), n -> n == to, n -> steps(map, n)).orElseThrow().nodes();
    }

    private static List<Step<Integer>> steps(CityMap map, int node) {
        List<Step<Integer>> steps = new ArrayList<>();
        for (int next : map.neighbors(node)) {
            steps.add(new Step<>(next, 1));
        }
        return steps;
    }
}
