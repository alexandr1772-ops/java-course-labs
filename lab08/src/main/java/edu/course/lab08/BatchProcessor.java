package edu.course.lab08;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/** Обрабатывает независимые элементы, сохраняя исходные позиции. */
public final class BatchProcessor<T, R> {

    public List<TaskResult<R>> processSequentially(
            List<T> inputs,
            TaskFunction<T, R> function) {
        List<TaskResult<R>> results = new ArrayList<>(inputs.size());
        for (T input : inputs) {
            int index = results.size();
            try {
                results.add(TaskResult.success(index, function.apply(input)));
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Sequential processing interrupted", error);
            } catch (Exception error) {
                results.add(TaskResult.failure(index, error));
            }
        }
        return results;
    }

    public List<TaskResult<R>> processConcurrently(
            List<T> inputs,
            TaskFunction<T, R> function,
            ExecutorService executor) throws InterruptedException {
        List<Future<R>> futures = new ArrayList<>(inputs.size());
        try {
            for (T input : inputs) {
                Callable<R> task = () -> function.apply(input);
                futures.add(executor.submit(task));
            }

            List<TaskResult<R>> results = new ArrayList<>(inputs.size());
            for (Future<R> future : futures) {
                int index = results.size();
                try {
                    results.add(TaskResult.success(index, future.get()));
                } catch (ExecutionException error) {
                    if (error.getCause() instanceof Error fatal) {
                        throw fatal;
                    }
                    Exception cause = error.getCause() instanceof Exception exception ? exception : error;
                    results.add(TaskResult.failure(index, cause));
                }
            }
            return results;
        } catch (InterruptedException | RuntimeException | Error error) {
            for (Future<R> future : futures) {
                future.cancel(true);
            }
            throw error;
        }
    }
}
