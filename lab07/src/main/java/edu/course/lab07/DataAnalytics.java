package edu.course.lab07;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public final class DataAnalytics {
    public List<DataSample> filterByStatus(List<DataSample> samples, SampleStatus status) {
        Objects.requireNonNull(status, "Status is required");
        return samples.stream()
                .filter(sample -> sample.getStatus() == status)
                .toList();
    }

    public List<String> sortedLabels(List<DataSample> samples) {
        return samples.stream()
                .map(DataSample::getLabel)
                .map(label -> label.strip().toLowerCase(Locale.ROOT))
                .sorted()
                .toList();
    }

    public Map<String, Long> countBySource(List<DataSample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(DataSample::getSource, Collectors.counting()));
    }

    public Optional<DataSample> maxByFeatureCount(List<DataSample> samples) {
        return samples.stream()
                .max(Comparator.comparingInt(DataSample::getFeatureCount));
    }

    public List<DataSample> sortedByFeatureCountAndId(List<DataSample> samples) {
        return samples.stream()
                .sorted(Comparator.comparingInt(DataSample::getFeatureCount)
                        .thenComparing(DataSample::getId))
                .toList();
    }

    public Map<String, Double> averageFeatureCountBySource(List<DataSample> samples) {
        return samples.stream()
                .collect(Collectors.groupingBy(DataSample::getSource,
                        Collectors.averagingInt(DataSample::getFeatureCount)));
    }
}
