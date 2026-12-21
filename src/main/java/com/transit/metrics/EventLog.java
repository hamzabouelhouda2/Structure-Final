package com.transit.metrics;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Le journal des événements de la ville (FAIT Q11) : plusieurs producteurs, un seul consommateur.
 *
 * <p>Les <b>producteurs</b> sont les clients : ils publient pendant les phases parallèles, depuis
 * plusieurs threads à la fois, dans une {@link ConcurrentLinkedQueue}, une file thread-safe sans verrou.
 *
 * <p>Le <b>consommateur</b> est le moteur : lui seul appelle {@link #drain()} pendant la phase de bilan.
 * Il garde les derniers événements dans une {@link ArrayDeque}. Comme aucun autre thread n'y touche,
 * elle n'a pas besoin d'être thread-safe.
 */
public final class EventLog {

    /** Nombre d'événements gardés pour le tableau de bord. */
    public static final int HISTORY_SIZE = 10;

    private final ConcurrentLinkedQueue<Event> published = new ConcurrentLinkedQueue<>();
    private final Deque<Event> latest = new ArrayDeque<>(HISTORY_SIZE + 1);

    /** Publie un événement. Peut être appelé depuis n'importe quel thread. */
    public void publish(Event event) {
        published.offer(event);
    }

    /**
     * Vide la file des événements publiés et ne garde que les {@value #HISTORY_SIZE} plus récents.
     * Thread du moteur seulement.
     *
     * @return le nombre d'événements retirés de la file
     */
    public int drain() {
        int drained = 0;
        Event event;
        while ((event = published.poll()) != null) {
            latest.addFirst(event);
            if (latest.size() > HISTORY_SIZE) {
                latest.removeLast();
            }
            drained++;
        }
        return drained;
    }

    /** Les derniers événements, le plus récent en premier. Thread du moteur seulement. */
    public List<Event> latest() {
        return List.copyOf(latest);
    }
}
