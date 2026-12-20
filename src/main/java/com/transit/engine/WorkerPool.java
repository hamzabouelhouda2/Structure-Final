package com.transit.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

/**
 * Les ouvriers du moteur (Q13) : un nombre fixe de threads, créés une seule fois et réutilisés à chaque
 * tick, qui se partagent les agents d'une phase parallèle en tranches à peu près égales.
 */
final class WorkerPool implements AutoCloseable {

    private final int workers;
    private final ExecutorService executor;

    WorkerPool(int workers) {
        this.workers = workers;
        AtomicInteger number = new AtomicInteger();
        this.executor = Executors.newFixedThreadPool(workers, task -> {
            Thread thread = new Thread(task, "simulation-worker-" + number.incrementAndGet());
            thread.setDaemon(true); // comme le moteur : ne retient pas le programme à la fermeture de la fenêtre
            return thread;
        });
    }

    /**
     * Applique {@code action} à chaque agent, une tranche par ouvrier, et ne rend la main qu'une fois
     * <b>toutes</b> les tranches terminées. Personne ne doit modifier la liste pendant ce temps.
     *
     * @throws CancellationException si le thread appelant est interrompu pendant l'attente (arrêt du moteur)
     */
    <T> void forEach(List<T> agents, Consumer<T> action) {
        List<Callable<Void>> tasks = new ArrayList<>();
        for (List<T> slice : slices(agents, workers)) {
            tasks.add(() -> {
                slice.forEach(action);
                return null;
            });
        }
        try {
            for (Future<Void> done : executor.invokeAll(tasks)) {
                done.get(); // déjà terminée : sert à ne pas cacher une erreur survenue chez un ouvrier
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CancellationException("Moteur arrêté pendant une phase parallèle");
        } catch (ExecutionException e) {
            throw new IllegalStateException("Un agent a échoué pendant une phase parallèle", e.getCause());
        }
    }

    /** Découpe la liste en {@code count} tranches au plus, dont les tailles diffèrent d'au plus un, sans tranche vide. */
    static <T> List<List<T>> slices(List<T> items, int count) {
        int sliceCount = Math.min(count, items.size());
        List<List<T>> slices = new ArrayList<>(sliceCount);
        for (int i = 0; i < sliceCount; i++) {
            slices.add(items.subList(start(i, sliceCount, items.size()), start(i + 1, sliceCount, items.size())));
        }
        return slices;
    }

    private static int start(int slice, int sliceCount, int size) {
        return (int) ((long) slice * size / sliceCount);
    }

    @Override
    public void close() {
        executor.shutdownNow();
    }
}
