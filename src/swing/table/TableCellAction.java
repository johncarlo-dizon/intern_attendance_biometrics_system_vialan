/**
 * CLASS: TableCellAction
 * Extends DefaultCellEditor to provide a custom cell editor for Action cells.
 * Purpose: Display Action buttons (update/delete) inside a JTable cell.
 *          Ensures clicking the buttons works and the table keeps the correct ModelAction object.
 */
package swing.table;

import java.awt.Color;
import java.awt.Component;
import javax.swing.DefaultCellEditor;
import javax.swing.JCheckBox;
import javax.swing.JTable;

 
public class TableCellAction extends DefaultCellEditor{
    
    // Holds the ModelAction data for the current cell
    private ModelAction data;

    // Constructor: call parent DefaultCellEditor with a dummy component (JCheckBox)
    public TableCellAction(){
        super(new JCheckBox()); // JCheckBox is not used; needed for superclass constructor
    }

    // Return the component used for editing the cell (the Action buttons)
    @Override
    public Component getTableCellEditorComponent(JTable table, Object o, boolean isSelected, int row, int column) {
        // Cast the object to ModelAction   
        data = (ModelAction) o;
        // Create the Action component (buttons)
        Action cell = new  Action(data);
        // Highlight the cell background while editing
        cell.setBackground(new Color(239,244,255));
        return cell;
    }

    // Return the value of the editor when editing is stopped
    @Override
    public Object getCellEditorValue() {
        return data;
    }
    
    
    
}
