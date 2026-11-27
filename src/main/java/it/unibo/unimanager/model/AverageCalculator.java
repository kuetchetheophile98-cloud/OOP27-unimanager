package it.unibo.unimanager.model;

import java.util.Collection;
import java.util.OptionalDouble;

/**
 * Strategy for computing the average of a set of grades (Strategy pattern).
 * It allows new kinds of average to be added without changing {@link University}.
 */
public interface AverageCalculator {

    /**
     * @param grades the grades to consider
     * @return the average, or an empty value if there are no grades
     */
    OptionalDouble calculate(Collection<Grade> grades);

    /** @return the name of the average, suitable for display */
    String getName();
}
