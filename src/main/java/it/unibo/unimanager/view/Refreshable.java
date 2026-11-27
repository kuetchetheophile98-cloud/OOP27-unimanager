package it.unibo.unimanager.view;

/** View component that can reload its own data from the controller. */
interface Refreshable {

    /** Reloads tables and lists from the current state of the model. */
    void refresh();
}
