package swing.jay;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableModel;

public class CustomTable extends JTable {
    
    private Color headerBackground = new Color(52,104,116);
//    private Color headerBackground = new Color(41, 128, 185);
    private Color headerForeground = Color.WHITE;
    private Color rowEvenColor = Color.WHITE;
    private Color rowOddColor = new Color(245, 245, 245);
    private Color selectionBackground = new Color(52, 152, 219);
    private Color selectionForeground = Color.WHITE;
    private Color gridColor = new Color(220, 220, 220);
    
    private DefaultTableCellRenderer customRenderer;
    
    public CustomTable() {
        super();
        initComponents();
    }
    
    public CustomTable(DefaultTableModel model) {
        super(model);
        initComponents();
    }
    
    @Override
    public void setModel(TableModel dataModel) {
        super.setModel(dataModel);
        // Reapply styling after model is set
        if (customRenderer != null) {
            setDefaultRenderer(Object.class, customRenderer);
        }
        updateTableHeader();
    }
    
    @Override
    protected JTableHeader createDefaultTableHeader() {
        return new JTableHeader(columnModel) {
            @Override
            public void updateUI() {
                super.updateUI();
                // Reapply header styling after UI update
                setBackground(headerBackground);
                setForeground(headerForeground);
                setFont(new Font("Segoe UI", Font.BOLD, 14));
                setReorderingAllowed(false);
                setOpaque(true);
            }
        };
    }
    
    private void initComponents() {
        setShowHorizontalLines(true);
        setShowVerticalLines(true);
        setGridColor(gridColor);
        setRowHeight(35);
        setSelectionBackground(selectionBackground);
        setSelectionForeground(selectionForeground);
        setFont(new Font("Segoe UI", Font.PLAIN, 13));
        setOpaque(true);
        
        // Update table header
        updateTableHeader();
        
        // Create and apply custom renderer
        createCustomRenderer();
    }
    
    private void updateTableHeader() {
        JTableHeader header = getTableHeader();
        if (header != null) {
            header.setBackground(headerBackground);
            header.setForeground(headerForeground);
            header.setFont(new Font("Segoe UI", Font.BOLD, 14));
            header.setReorderingAllowed(false);
            header.setOpaque(true);
            header.setDefaultRenderer(new HeaderRenderer());
            header.repaint();
        }
    }
    
    private void createCustomRenderer() {
        customRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (isSelected) {
                    c.setBackground(selectionBackground);
                    c.setForeground(selectionForeground);
                } else {
                    if (row % 2 == 0) {
                        c.setBackground(rowEvenColor);
                    } else {
                        c.setBackground(rowOddColor);
                    }
                    c.setForeground(Color.BLACK);
                }
                
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 10, 0, 10));
                }
                
                return c;
            }
        };
        
        setDefaultRenderer(Object.class, customRenderer);
    }
    
    // Custom header renderer to ensure consistent styling
    private class HeaderRenderer extends DefaultTableCellRenderer {
        public HeaderRenderer() {
            setHorizontalAlignment(JLabel.CENTER);
        }
        
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            c.setBackground(headerBackground);
            c.setForeground(headerForeground);
            c.setFont(new Font("Segoe UI", Font.BOLD, 14));
            setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, headerBackground.darker()),
                javax.swing.BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            return c;
        }
    }
    
    @Override
    public void updateUI() {
        super.updateUI();
        // Reapply all custom styling after Look and Feel changes
        if (customRenderer != null) {
            setDefaultRenderer(Object.class, customRenderer);
        }
        updateTableHeader();
    }
    
    // Getters and Setters
    public Color getHeaderBackground() {
        return headerBackground;
    }
    
    public void setHeaderBackground(Color headerBackground) {
        this.headerBackground = headerBackground;
        updateTableHeader();
    }
    
    public Color getHeaderForeground() {
        return headerForeground;
    }
    
    public void setHeaderForeground(Color headerForeground) {
        this.headerForeground = headerForeground;
        updateTableHeader();
    }
    
    public Color getRowEvenColor() {
        return rowEvenColor;
    }
    
    public void setRowEvenColor(Color rowEvenColor) {
        this.rowEvenColor = rowEvenColor;
        repaint();
    }
    
    public Color getRowOddColor() {
        return rowOddColor;
    }
    
    public void setRowOddColor(Color rowOddColor) {
        this.rowOddColor = rowOddColor;
        repaint();
    }
}