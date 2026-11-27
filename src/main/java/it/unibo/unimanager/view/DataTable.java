package it.unibo.unimanager.view;

import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Read-only table, filled with rows of values already prepared for display. */
final class DataTable extends JTable {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel tableModel;

    /**
     * @param columns column headers
     */
    DataTable(final String... columns) {
        super(new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(final int row, final int column) {
                return false;
            }
        });
        this.tableModel = (DefaultTableModel) getModel();
        setFillsViewportHeight(true);
        setRowHeight(24);
    }

    /**
     * Replaces all the rows of the table.
     *
     * @param rows the new rows, one per element
     */
    void setRows(final List<Object[]> rows) {
        tableModel.setRowCount(0);
        for (final Object[] row : rows) {
            tableModel.addRow(row);
        }
    }
}
