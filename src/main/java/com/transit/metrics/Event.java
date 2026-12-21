package com.transit.metrics;

/**
 * Un événement de la ville, pour le journal du tableau de bord (FAIT Q11).
 *
 * @param tick le tick où l'événement a eu lieu
 * @param text la description, courte : elle est construite pendant la phase parallèle des clients
 */
public record Event(long tick, String text) {
}
