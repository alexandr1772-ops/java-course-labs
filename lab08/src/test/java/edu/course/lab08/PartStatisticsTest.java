package edu.course.lab08;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class PartStatisticsTest {
    @Test
    void handlesIndependentPartsWithoutChangingValuesOrList() throws InterruptedException {
        double[] first = {1.5, -2, 5};
        List<double[]> parts = new ArrayList<>(List.of(first, new double[0], new double[]{7}));
        List<double[]> original = List.copyOf(parts);
        BatchProcessor<double[], PartStatistics> processor = new BatchProcessor<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            for (List<TaskResult<PartStatistics>> results : List.of(
                    processor.processSequentially(parts, PartStatistics::calculate),
                    processor.processConcurrently(parts, PartStatistics::calculate, executor))) {
                assertEquals(new PartStatistics(4.5, 1.5), results.get(0).value());
                assertInstanceOf(IllegalArgumentException.class, results.get(1).error());
                assertEquals(new PartStatistics(7, 7), results.get(2).value());
            }
        }
        assertEquals(original, parts);
        assertArrayEquals(new double[]{1.5, -2, 5}, first);
    }

    @Test
    void rejectsMissingNonFiniteAndOverflowingData() {
        assertThrows(IllegalArgumentException.class, () -> PartStatistics.calculate(null));
        assertThrows(IllegalArgumentException.class, () -> PartStatistics.calculate(new double[]{Double.NaN}));
        assertThrows(IllegalArgumentException.class, () -> PartStatistics.calculate(new double[]{Double.POSITIVE_INFINITY}));
        assertThrows(ArithmeticException.class, () ->
                PartStatistics.calculate(new double[]{Double.MAX_VALUE, Double.MAX_VALUE}));
    }
}
