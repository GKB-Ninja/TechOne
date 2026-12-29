package com.techone;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/** RETURN-04: runs several changes at the same moment, for the tests against {@link TestDatabase}. */
public final class AtOnce {

    private AtOnce() {
    }

    /**
     * Runs each change in its own thread and returns their outcomes in the same order. The threads
     * wait for each other, so the changes start together.
     */
    public static <T> List<T> run(List<Callable<T>> changes) throws Exception {
        CyclicBarrier together = new CyclicBarrier(changes.size());
        ExecutorService people = Executors.newFixedThreadPool(changes.size());
        try {
            List<Future<T>> running = new ArrayList<>();
            for (Callable<T> change : changes) {
                running.add(people.submit(() -> {
                    together.await(10, TimeUnit.SECONDS);
                    return change.call();
                }));
            }
            List<T> outcomes = new ArrayList<>();
            for (Future<T> change : running) {
                outcomes.add(change.get(30, TimeUnit.SECONDS));
            }
            return outcomes;
        } finally {
            people.shutdownNow();
        }
    }
}
