package com.transit.metrics;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Q11 : le journal des événements, avec plusieurs producteurs et un seul consommateur. */
class EventLogTest {

    private static final int THREADS = 8;
    private static final int EVENTS_PER_THREAD = 10_000;

    @Test
    void noEventIsLostWhenManyThreadsPublishAtOnce() throws Exception {
        EventLog log = new EventLog();
        CountDownLatch startGate = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(THREADS)) {
            for (int t = 0; t < THREADS; t++) {
                pool.submit(() -> {
                    startGate.await();
                    for (int i = 0; i < EVENTS_PER_THREAD; i++) {
                        log.publish(new Event(i, "événement"));
                    }
                    return null;
                });
            }
            startGate.countDown();
        } // close() attend la fin de toutes les tâches

        assertEquals(THREADS * EVENTS_PER_THREAD, log.drain());
        assertEquals(EventLog.HISTORY_SIZE, log.latest().size());
    }

    @Test
    void onlyTheMostRecentEventsAreKeptNewestFirst() {
        EventLog log = new EventLog();
        int published = EventLog.HISTORY_SIZE + 2;
        for (int tick = 1; tick <= published; tick++) {
            log.publish(new Event(tick, "événement " + tick));
        }
        log.drain();

        List<Event> latest = log.latest();
        assertEquals(EventLog.HISTORY_SIZE, latest.size());
        assertEquals(published, latest.getFirst().tick());
        assertEquals(published - EventLog.HISTORY_SIZE + 1, latest.getLast().tick());
    }

    @Test
    void drainingAnEmptyLogKeepsTheHistory() {
        EventLog log = new EventLog();
        log.publish(new Event(1, "événement"));
        log.drain();
        assertEquals(0, log.drain());
        assertEquals(1, log.latest().size());
    }
}
