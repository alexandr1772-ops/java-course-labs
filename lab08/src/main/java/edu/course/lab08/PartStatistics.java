package edu.course.lab08;

public record PartStatistics(double sum, double average) {
    public static PartStatistics calculate(double[] part) {
        if (part == null || part.length == 0) {
            throw new IllegalArgumentException("Data part must not be null or empty");
        }
        double sum = 0;
        for (double value : part) {
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Values must be finite");
            }
            sum += value;
        }
        if (!Double.isFinite(sum)) {
            throw new ArithmeticException("Sum is outside the double range");
        }
        return new PartStatistics(sum, sum / part.length);
    }
}
