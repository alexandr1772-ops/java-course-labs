package edu.course.lab07;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataAnalyticsTest {
    private final DataAnalytics analytics = new DataAnalytics();
    private final DataSample first = new DataSample("A", " Dog ", "camera", 5, SampleStatus.READY);
    private final DataSample second = new DataSample("B", "CAT", "archive", 5, SampleStatus.DONE);
    private final DataSample third = new DataSample("C", " cat ", "camera", 2, SampleStatus.READY);
    private final List<DataSample> samples = List.of(second, first, third);

    @Test
    void emptyListHasNoMaximumOrGroups() {
        assertEquals(Optional.empty(), analytics.maxByFeatureCount(List.of()));
        assertTrue(analytics.filterByStatus(List.of(), SampleStatus.READY).isEmpty());
        assertTrue(analytics.sortedLabels(List.of()).isEmpty());
        assertTrue(analytics.sortedByFeatureCountAndId(List.of()).isEmpty());
        assertTrue(analytics.countBySource(List.of()).isEmpty());
        assertTrue(analytics.averageFeatureCountBySource(List.of()).isEmpty());
    }

    @Test
    void singleSampleIsItsOwnMaximum() {
        assertEquals(Optional.of(first), analytics.maxByFeatureCount(List.of(first)));
        assertEquals(Optional.of(first), analytics.maxByFeatureCount(List.of(third, first)));
    }

    @Test
    void filterKeepsEncounterOrderAndCanReturnNoMatches() {
        assertEquals(List.of(first, third), analytics.filterByStatus(samples, SampleStatus.READY));
        assertTrue(analytics.filterByStatus(samples, SampleStatus.IN_PROGRESS).isEmpty());
    }

    @Test
    void normalizesBeforeSortingAndKeepsRepeatedLabels() {
        assertEquals(List.of("cat", "cat", "dog"), analytics.sortedLabels(samples));
    }

    @Test
    void groupsCountsAndFractionalAveragesBySource() {
        assertEquals(Map.of("camera", 2L, "archive", 1L), analytics.countBySource(samples));
        assertEquals(Map.of("camera", 3.5, "archive", 5.0), analytics.averageFeatureCountBySource(samples));
    }

    @Test
    void ordersTiesByIdAndLeavesMutableInputUntouched() {
        List<DataSample> input = new ArrayList<>(samples);
        List<DataSample> sorted = analytics.sortedByFeatureCountAndId(input);
        assertNotSame(input, sorted);
        assertEquals(List.of(third, first, second), sorted);
        assertEquals(samples, input);
    }
}
