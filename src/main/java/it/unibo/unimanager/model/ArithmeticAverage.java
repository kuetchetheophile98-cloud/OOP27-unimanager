package it.unibo.unimanager.model;

import java.util.Collection;
import java.util.OptionalDouble;

/** Arithmetic average: every grade has the same weight. */
public final class ArithmeticAverage implements AverageCalculator {

    @Override
    public OptionalDouble calculate(final Collection<Grade> grades) {
        return grades.stream().mapToInt(Grade::getValue).average();
    }

    @Override
    public String getName() {
        return "Arithmetic average";
    }
}
