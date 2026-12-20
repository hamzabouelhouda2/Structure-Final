package com.transit.metrics;

import com.transit.model.Time;

import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Q1 : le record d'attente ne rate aucune valeur, même quand plusieurs threads le battent en même temps. */
class LongestWaitTest {

    private static final int THREADS = 8;
    private static final int WAITS_PER_THREAD = 100_000;
    private static final long RECORD = 999_999;
    private static final int ROUNDS = 100_000;

    @Test
    void theRecordSurvivesConcurrentBoardings() throws Exception {
        Metrics metrics = new Metrics();
        CountDownLatch startGate = new CountDownLatch(1);
        try (ExecutorService pool = Executors.newFixedThreadPool(THREADS)) {
            for (int t = 0; t < THREADS; t++) {
                int thread = t;
                pool.submit(() -> {
                    Random random = new Random(thread);
                    startGate.await();
                    for (int i = 0; i < WAITS_PER_THREAD; i++) {
                        boolean isRecord = thread == 0 && i == WAITS_PER_THREAD / 2;
                        metrics.recordBoarding(isRecord ? RECORD : random.nextLong(RECORD));
                    }
                    return null;
                });
            }
            startGate.countDown();
        } // close() attend la fin de toutes les tâches

        assertEquals(Time.ticksToMinutes(RECORD), metrics.longestWaitMinutes());
    }

    /** À chaque manche, deux clients battent le record en même temps : le plus grand des deux doit rester. */
    @Test
    void whenTwoCustomersBeatTheRecordTogetherTheLongestWaitWins() throws Exception {
        Metrics metrics = new Metrics();
        AtomicInteger round = new AtomicInteger();
        AtomicInteger lostRecords = new AtomicInteger();
        CyclicBarrier bothBoarded = new CyclicBarrier(2, () -> {
            long longest = 2L * round.getAndIncrement() + 2;
            if (metrics.longestWaitMinutes() != Time.ticksToMinutes(longest)) {
                lostRecords.incrementAndGet();
            }
        });
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            for (int c = 1; c <= 2; c++) {
                int customer = c;
                pool.submit(() -> {
                    for (int r = 0; r < ROUNDS; r++) {
                        metrics.recordBoarding(2L * r + customer);
                        bothBoarded.await();
                    }
                    return null;
                });
            }
        }
        assertEquals(ROUNDS, round.get());
        assertEquals(0, lostRecords.get());
    }

    @Test
    void aShorterWaitNeverLowersTheRecord() {
        Metrics metrics = new Metrics();
        assertEquals(0, metrics.longestWaitMinutes(), "aucune montée : pas encore de record");
        metrics.recordBoarding(420);
        metrics.recordBoarding(30);
        assertEquals(42, metrics.longestWaitMinutes());
    }
}
