package it.unibo.unimanager.model;

import java.util.Collection;
import java.util.OptionalDouble;

/** Weighted average: every grade weighs as much as the credits of its course. */
public final class WeightedAverage implements AverageCalculator {

    @Override
    public OptionalDouble calculate(final Collection<Grade> grades) {
        final int totalCredits = grades.stream().mapToInt(g -> g.getCourse().getCredits()).sum();
        if (totalCredits == 0) {
            return OptionalDouble.empty();
        }
        final double sum = grades.stream()
                .mapToDouble(g -> (double) g.getValue() * g.getCourse().getCredits())
                .sum();
        return OptionalDouble.of(sum / totalCredits);
    }

    @Override
    public String getName() {
        return "Weighted average (CFU)";
    }
}
