package edu.course.lab08;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@Timeout(10)
class BatchProcessorTest {
    private final BatchProcessor<Integer, Integer> processor = new BatchProcessor<>();

    @Test
    void exampleCollectsThreeFuturesInSubmissionOrder() throws Exception {
        assertEquals(List.of(10, 20, 30), new ExecutorExample().runTasks());
    }

    @Test
    void emptyBatchDoesNotCallFunction() throws InterruptedException {
        TaskFunction<Integer, Integer> function = value -> fail("Unexpected task");
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            assertTrue(processor.processSequentially(List.of(), function).isEmpty());
            assertTrue(processor.processConcurrently(List.of(), function, executor).isEmpty());
        }
    }

    @Test
    void keepsInputOrderWhenFirstTaskWaitsForSecond() throws Exception {
        CountDownLatch thirdStarted = new CountDownLatch(1);
        List<Integer> inputs = new ArrayList<>(List.of(1, 2, 3));
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            List<TaskResult<Integer>> results = processor.processConcurrently(inputs, value -> {
                if (value == 1) {
                    // При двух потоках третья задача начнётся только после завершения второй.
                    thirdStarted.await();
                } else if (value == 3) {
                    thirdStarted.countDown();
                }
                return value * 10;
            }, executor);

            assertEquals(List.of(10, 20, 30), results.stream().map(TaskResult::value).toList());
            assertEquals(List.of(0, 1, 2), results.stream().map(TaskResult::index).toList());
            assertEquals(List.of(1, 2, 3), inputs);
            assertFalse(executor.isShutdown());
            assertEquals(42, executor.submit(() -> 42).get());
        } finally {
            executor.shutdown();
        }
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
    }

    @Test
    void preservesCheckedExceptionAndBothSuccessfulNeighbors() throws InterruptedException {
        IOException error = new IOException("Cannot read data part");
        TaskFunction<Integer, Integer> function = value -> {
            if (value == 0) {
                throw error;
            }
            return 12 / value;
        };
        List<Integer> inputs = List.of(3, 0, 4);
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            for (List<TaskResult<Integer>> results : List.of(
                    processor.processSequentially(inputs, function),
                    processor.processConcurrently(inputs, function, executor))) {
                assertEquals(3, results.size());
                assertTrue(results.get(0).isSuccess());
                assertEquals(4, results.get(0).value());
                assertFalse(results.get(1).isSuccess());
                assertEquals(1, results.get(1).index());
                assertSame(error, results.get(1).error());
                assertNull(results.get(1).value());
                assertEquals(3, results.get(2).value());
                assertNull(results.get(2).error());
            }
        }
    }

    @Test
    void interruptingCallerCancelsRunningTaskAndLeavesPoolUsable() throws Exception {
        Thread caller = Thread.currentThread();
        CountDownLatch blocked = new CountDownLatch(1);
        CountDownLatch cancelled = new CountDownLatch(1);
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            try {
                assertThrows(InterruptedException.class, () ->
                        processor.processConcurrently(List.of(1), value -> {
                            caller.interrupt();
                            try {
                                blocked.await();
                            } catch (InterruptedException error) {
                                cancelled.countDown();
                                throw error;
                            }
                            return value;
                        }, executor));
                assertTrue(cancelled.await(5, TimeUnit.SECONDS));
                assertEquals(2, executor.submit(() -> 2).get());
            } finally {
                blocked.countDown();
            }
        }
    }

    @Test
    void sequentialInterruptionRestoresInterruptFlagAndStops() {
        try {
            IllegalStateException error = assertThrows(IllegalStateException.class, () ->
                    processor.processSequentially(List.of(1), value -> {
                        throw new InterruptedException();
                    }));
            assertInstanceOf(InterruptedException.class, error.getCause());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }
}
