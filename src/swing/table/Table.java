// CLASS THAT EXTENDS TO TABLE
package swing.table;

import com.raven.swing.scrollbar.ScrollBarCustom;
import java.awt.Color;
import java.awt.Component;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;

 
public class Table extends JTable{
    
    public Table(){
        
        
        setShowHorizontalLines(true); // Enable horizontal grid lines between rows
        setShowVerticalLines(false); // Disable vertical grid lines for a cleaner look
        setGridColor(new Color(230,230,230));  // Set grid line color
        setRowHeight(40); // Set fixed row height for better spacing
        
        
        getTableHeader().setResizingAllowed(false); // Prevent column resizing from the table header
        
        // Apply a custom header renderer for all table columns
        getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer(){
            @Override
            public Component getTableCellRendererComponent(JTable table, Object o, boolean isSelected, boolean hasFocus, int row, int column) {
               
                // Create custom header component with column title
                TableHeader header = new TableHeader(o + "");
                
                // Center-align the header text for the Action column
                if(column == 4){
                    header.setHorizontalAlignment(JLabel.CENTER);
                }
                return header;
            }            
        });
        
        
        // Set a custom renderer for all table cells to handle different object types
        setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            @Override
            public Component getTableCellRendererComponent(JTable table, Object o, boolean selected, boolean focus, int row, int column) {
            
                // CASE 1: Cell contains a student profile (icon + name)
                if(o instanceof ModelProfile){
                    ModelProfile data = (ModelProfile)o;
                    
                    // Create a Profile component to display the icon and name
                    Profile cell = new Profile(data);
                    
                    // Highlight row background if selected
                    if(selected){
                        cell.setBackground(new Color(239,245,255));
                    }else{
                        cell.setBackground(Color.WHITE);
                    }
                    return cell;
                
                    
                // CASE 2: Cell contains row actions (update/delete buttons)    
                }else if(o instanceof ModelAction){
                
                    ModelAction data = (ModelAction)o;
                    
                    // Create an Action component to display update/delete buttons
                    Action cell = new Action(data);
                    
                    // Highlight row background if selected 
                    if(selected){
                        cell.setBackground(new Color(239,245,255));
                    }else{
                        cell.setBackground(Color.WHITE);
                    }
                    return cell;
                
                // CASE 3: Default cell rendering for other types of data    
                }else{
                    // Use default JLabel rendering
                    Component com =  super.getTableCellRendererComponent(table, o, selected, focus, row, column); 
                    
                    // Remove focus border for cleaner look
                    setBorder(noFocusBorder);
                    
                    // Set default text color
                    com.setForeground(new Color(102,102,102));
                    
                    // Highlight row background if selected
                    if(selected){
                        com.setBackground(new Color(239,245,255));
                    }else{
                        com.setBackground(Color.WHITE);
                    }
                    return com;
                }
            }
            
        });
    }

    @Override
    public TableCellEditor getCellEditor(int row, int column) {
      // If the column is the Action column (index 4)
      if (column == 4) {
        return new TableCellAction(); // Custom editor for Action
      } else if (column == 0) { // Profile column
        return new TableCellProfile(); // Custom editor for Profile
      }else{
          // Use the default editor for all other columns (e.g., text, numbers)
          return super.getCellEditor(row, column); 
      }
    }
    
    
    // Add a row of data to the JTable
    public void addRow(Object[]row){
        // Get the table's DefaultTableModel to modify the rows
        DefaultTableModel mod = (DefaultTableModel)getModel();
        
        // Add the new row to the model (will automatically appear in the table)
        mod.addRow(row);
    }
    
    
    // Configure and style the table's scroll pane appearance
    public void fixTable(JScrollPane scroll) {
        
        // Set the viewport background color to white
        scroll.getViewport().setBackground(Color.WHITE);
        
        // Apply a custom vertical scrollbar
        scroll.setVerticalScrollBar(new ScrollBarCustom());
        
        // Create a panel to fill the top-right corner of the scroll pane
        // (prevents default gray corner from showing)
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        scroll.setCorner(JScrollPane.UPPER_RIGHT_CORNER, p);
        
        // Remove the default scroll pane border
        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        
    }
    
}
