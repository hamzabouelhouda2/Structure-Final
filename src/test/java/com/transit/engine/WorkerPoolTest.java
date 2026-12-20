package com.transit.engine;

import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Q13 : chaque agent est traité une fois, et la phase suivante attend la fin de toutes les tranches. */
class WorkerPoolTest {

    private static final int AGENTS = 1_003; // pas un multiple du nombre d'ouvriers
    private static final int PHASES = 500;

    private final List<Integer> agents = IntStream.range(0, AGENTS).boxed().toList();

    @Test
    void slicesCoverTheListInOrderWithSizesThatDifferByAtMostOne() {
        List<List<Integer>> slices = WorkerPool.slices(agents, 4);
        assertEquals(agents, slices.stream().flatMap(List::stream).toList());
        assertEquals(List.of(250, 251, 251, 251), slices.stream().map(List::size).toList());
    }

    @Test
    void thereIsNeverAnEmptySlice() {
        assertEquals(List.of(List.of(0), List.of(1)), WorkerPool.slices(List.of(0, 1), 8));
        assertEquals(List.of(), WorkerPool.slices(List.of(), 8));
    }

    @Test
    void aPhaseStartsOnlyAfterEveryAgentFinishedThePreviousOne() {
        AtomicIntegerArray phasesDone = new AtomicIntegerArray(AGENTS);
        AtomicInteger early = new AtomicInteger();
        try (WorkerPool pool = new WorkerPool(4)) {
            for (int phase = 0; phase < PHASES; phase++) {
                int expected = phase;
                pool.forEach(agents, i -> {
                    if (phasesDone.get(AGENTS - 1 - i) < expected) { // un agent d'une autre tranche est en retard
                        early.incrementAndGet();
                    }
                    phasesDone.incrementAndGet(i);
                });
            }
        }
        assertEquals(0, early.get());
        assertTrue(agents.stream().allMatch(i -> phasesDone.get(i) == PHASES));
    }

    @Test
    void anErrorInAWorkerIsNotHidden() {
        try (WorkerPool pool = new WorkerPool(2)) {
            var error = assertThrows(IllegalStateException.class, () -> pool.forEach(agents, i -> {
                throw new ArithmeticException("agent " + i);
            }));
            assertEquals(ArithmeticException.class, error.getCause().getClass());
        }
    }

    @Test
    void anInterruptedEngineAbandonsThePhase() {
        try (WorkerPool pool = new WorkerPool(2)) {
            CountDownLatch neverOpened = new CountDownLatch(1);
            Thread.currentThread().interrupt();
            assertThrows(CancellationException.class, () -> pool.forEach(agents, i -> waitFor(neverOpened)));
            assertTrue(Thread.interrupted(), "l'interruption reste visible pour la boucle du moteur");
        }
    }

    /** Bloque l'ouvrier jusqu'à ce que sa tâche soit annulée. */
    private static void waitFor(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
