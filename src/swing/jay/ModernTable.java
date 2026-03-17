package swing.jay;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

/**
 * Modern table with custom styling
 * @author 63999
 */
public class ModernTable extends JTable {
    
    private Color headerBackgroundColor = new Color(245, 245, 245);
    private Color headerForegroundColor = new Color(52,104,116);
//    private Color headerForegroundColor = new Color(50, 50, 50);
    private Color rowBackgroundColor = Color.WHITE;
    private Color alternateRowBackgroundColor = new Color(250, 250, 250);
    private Color selectionBackgroundColor = new Color(66, 133, 244, 30);
    private Color selectionForegroundColor = new Color(33, 33, 33);
    private Color gridColor = new Color(230, 230, 230);
    
    public ModernTable() {
        super();
        init();
    }
    
    public ModernTable(TableModel dm) {
        super(dm);
        init();
    }
    
    public ModernTable(Object[][] rowData, Object[] columnNames) {
        super(rowData, columnNames);
        init();
    }
    
    private void init() {
        // Table styling
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setRowHeight(40);
        setShowGrid(true);
        setGridColor(gridColor);
        setIntercellSpacing(new java.awt.Dimension(0, 1));
        setSelectionBackground(selectionBackgroundColor);
        setSelectionForeground(selectionForegroundColor);
        setFillsViewportHeight(true);
        
        // Header styling
        JTableHeader header = getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(headerBackgroundColor);
        header.setForeground(headerForegroundColor);
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new ModernTableHeaderRenderer());
        
        // Cell renderer for alternating rows
        setDefaultRenderer(Object.class, new ModernTableCellRenderer());
    }
    
    // Custom header renderer
    private class ModernTableHeaderRenderer extends DefaultTableCellRenderer implements TableCellRenderer {
        
        public ModernTableHeaderRenderer() {
            setHorizontalAlignment(JLabel.LEFT);
            setBorder(new EmptyBorder(10, 15, 10, 15));
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            setBackground(headerBackgroundColor);
            setForeground(headerForegroundColor);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setText(value != null ? value.toString() : "");
            
            return this;
        }
    }
    
    // Custom cell renderer
    private class ModernTableCellRenderer extends DefaultTableCellRenderer {
        
        public ModernTableCellRenderer() {
            setBorder(new EmptyBorder(8, 15, 8, 15));
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            if (isSelected) {
                setBackground(selectionBackgroundColor);
                setForeground(selectionForegroundColor);
            } else {
                // Alternating row colors
                if (row % 2 == 0) {
                    setBackground(rowBackgroundColor);
                } else {
                    setBackground(alternateRowBackgroundColor);
                }
                setForeground(new Color(60, 60, 60));
            }
            
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            
            return this;
        }
    }
    
    // Getters and Setters
    public Color getHeaderBackgroundColor() {
        return headerBackgroundColor;
    }
    
    public void setHeaderBackgroundColor(Color headerBackgroundColor) {
        this.headerBackgroundColor = headerBackgroundColor;
        getTableHeader().setBackground(headerBackgroundColor);
        repaint();
    }
    
    public Color getHeaderForegroundColor() {
        return headerForegroundColor;
    }
    
    public void setHeaderForegroundColor(Color headerForegroundColor) {
        this.headerForegroundColor = headerForegroundColor;
        getTableHeader().setForeground(headerForegroundColor);
        repaint();
    }
    
    public Color getRowBackgroundColor() {
        return rowBackgroundColor;
    }
    
    public void setRowBackgroundColor(Color rowBackgroundColor) {
        this.rowBackgroundColor = rowBackgroundColor;
        repaint();
    }
    
    public Color getAlternateRowBackgroundColor() {
        return alternateRowBackgroundColor;
    }
    
    public void setAlternateRowBackgroundColor(Color alternateRowBackgroundColor) {
        this.alternateRowBackgroundColor = alternateRowBackgroundColor;
        repaint();
    }
    
    public Color getSelectionBackgroundColor() {
        return selectionBackgroundColor;
    }
    
    public void setSelectionBackgroundColor(Color selectionBackgroundColor) {
        this.selectionBackgroundColor = selectionBackgroundColor;
        setSelectionBackground(selectionBackgroundColor);
        repaint();
    }
    
    public Color getSelectionForegroundColor() {
        return selectionForegroundColor;
    }
    
    public void setSelectionForegroundColor(Color selectionForegroundColor) {
        this.selectionForegroundColor = selectionForegroundColor;
        setSelectionForeground(selectionForegroundColor);
        repaint();
    }
    
    public Color getTableGridColor() {
        return gridColor;
    }
    
    public void setTableGridColor(Color gridColor) {
        this.gridColor = gridColor;
        setGridColor(gridColor);
        repaint();
    }
}