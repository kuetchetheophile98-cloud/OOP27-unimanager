package it.unibo.unimanager.model;

/**
 * Observer of the changes of the university (Observer pattern). The view registers
 * itself to refresh every time the data changes.
 */
@FunctionalInterface
public interface UniversityListener {

    /** Invoked after every successful change to the university data. */
    void universityChanged();
}
