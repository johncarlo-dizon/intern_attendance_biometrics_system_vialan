
/**
 * CLASS: TableCellProfile
 * Extends DefaultCellEditor to provide a custom cell editor for Profile cells.
 * Purpose: When clicking on a Profile cell in a JTable, show the same Profile component
 *          (icon + name) instead of default JTextField or object reference.
 */

package swing.table;

import java.awt.Color;
import java.awt.Component;
import javax.swing.DefaultCellEditor;
import javax.swing.JCheckBox;
import javax.swing.JTable;

public class TableCellProfile extends DefaultCellEditor {

    // Holds the ModelProfile data for the currently edited cell
    private ModelProfile data;

    /**
     * Constructor
     * We pass a dummy JCheckBox to the DefaultCellEditor constructor because
     * DefaultCellEditor does not have a no-argument constructor.
     */
    public TableCellProfile() {
        super(new JCheckBox()); // dummy component, not used
    }

    /**
     * Returns the component used for editing the cell.
     * @param table JTable instance
     * @param o Object stored in the cell (should be ModelProfile)
     * @param isSelected true if the row is selected
     * @param row Row index
     * @param column Column index
     * @return Component to display inside the cell
     */
    @Override
    public Component getTableCellEditorComponent(JTable table, Object o,
                                                 boolean isSelected, int row, int column) {
        // Cast the object to ModelProfile
        data = (ModelProfile) o;

        // Use the same Profile component as the renderer to maintain consistent look
        Profile cell = new Profile(data);

        // Highlight the cell background while editing
        cell.setBackground(new Color(239, 244, 255));

        return cell;
    }

    /**
     * Returns the value of the editor when editing is stopped.
     * JTable will store this object back into the model.
     * @return The ModelProfile object of this cell
     */
    @Override
    public Object getCellEditorValue() {
        return data;
    }
}
