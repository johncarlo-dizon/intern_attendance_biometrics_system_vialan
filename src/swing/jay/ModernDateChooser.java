package swing.jay;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Modern date chooser - FULLY STANDALONE VERSION
 */
public class ModernDateChooser extends JPanel {
    
    private Color backgroundColor = Color.WHITE;
    private Color focusBackgroundColor = Color.WHITE;
    private Color borderColor = new Color(220, 220, 220);
    private Color focusBorderColor = new Color(66, 133, 244);
    private int cornerRadius = 8;
    private boolean isFocused = false;
    private int borderThickness = 1;
    
    private JTextField dateField;
    private Calendar selectedDate;
    private SimpleDateFormat dateFormat;
    private JDialog calendarDialog;
    
    public ModernDateChooser() {
        this("MM/dd/yyyy");
    }
    
    public ModernDateChooser(String datePattern) {
        this.dateFormat = new SimpleDateFormat(datePattern);
        this.selectedDate = Calendar.getInstance();
        init();
    }
    
    private void init() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(200, 40));
        
        // Date text field
        dateField = new JTextField();
        dateField.setEditable(false);
        dateField.setOpaque(false);
        dateField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateField.setForeground(new Color(50, 50, 50));
        dateField.setBorder(new EmptyBorder(10, 15, 10, 40));
        dateField.setCursor(new Cursor(Cursor.HAND_CURSOR));
        dateField.setText(dateFormat.format(selectedDate.getTime()));
        
        // Calendar button (icon)
        JButton calendarButton = new CalendarButton();
        calendarButton.addActionListener(e -> showCalendar());
        
        // Add components
        add(dateField, BorderLayout.CENTER);
        add(calendarButton, BorderLayout.EAST);
        
        // Focus listener
        dateField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                repaint();
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
                repaint();
            }
        });
        
        // Click listener to show calendar
        dateField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showCalendar();
            }
        });
    }
    
    private void showCalendar() {
        if (calendarDialog != null && calendarDialog.isVisible()) {
            return;
        }
        
        CalendarPanel calendarPanel = new CalendarPanel();
        
        // Create dialog
        calendarDialog = new JDialog();
        calendarDialog.setUndecorated(true);
        calendarDialog.setModal(true);
        
        // Position below the date chooser
        java.awt.Point location = getLocationOnScreen();
        calendarDialog.setLocation(location.x, location.y + getHeight() + 5);
        calendarDialog.add(calendarPanel);
        calendarDialog.pack();
        
        // Close on focus loss
        calendarDialog.addWindowFocusListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowLostFocus(java.awt.event.WindowEvent e) {
                calendarDialog.dispose();
            }
        });
        
        calendarDialog.setVisible(true);
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        int width = getWidth();
        int height = getHeight();
        
        // Draw background
        g2.setColor(isFocused ? focusBackgroundColor : backgroundColor);
        g2.fill(new RoundRectangle2D.Float(0, 0, width, height, cornerRadius, cornerRadius));
        
        // Draw border
        g2.setColor(isFocused ? focusBorderColor : borderColor);
        g2.setStroke(new java.awt.BasicStroke(borderThickness));
        g2.draw(new RoundRectangle2D.Float(
            borderThickness / 2f, 
            borderThickness / 2f, 
            width - borderThickness, 
            height - borderThickness, 
            cornerRadius, 
            cornerRadius
        ));
        
        g2.dispose();
        super.paintComponent(g);
    }
    
    // Calendar button
    private class CalendarButton extends JButton {
        
        public CalendarButton() {
            setOpaque(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(40, 40));
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int size = 18;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;
            
            // Draw calendar icon
            g2.setColor(new Color(100, 100, 100));
            g2.setStroke(new java.awt.BasicStroke(2));
            
            // Calendar body
            g2.drawRoundRect(x, y + 3, size, size - 3, 3, 3);
            
            // Calendar top bar
            g2.fillRoundRect(x, y + 3, size, 4, 3, 3);
            
            // Calendar rings
            g2.drawLine(x + 4, y, x + 4, y + 5);
            g2.drawLine(x + size - 4, y, x + size - 4, y + 5);
            
            g2.dispose();
        }
    }
    
    // Calendar panel - STANDALONE with proper layout
    private class CalendarPanel extends JPanel {
        
        private Calendar calendar;
        private JLabel monthYearLabel;
        private JPanel daysContainer;
        
        public CalendarPanel() {
            calendar = (Calendar) selectedDate.clone();
            
            setBackground(Color.WHITE);
            setBorder(javax.swing.BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(20, 20, 20, 20)
            ));
            
            setLayout(new BorderLayout(0, 15));
            
            // CRITICAL: Set size BEFORE adding components
            setPreferredSize(new Dimension(380, 400));
            setMinimumSize(new Dimension(380, 400));
            
            // Header with navigation
            JPanel headerPanel = createHeaderPanel();
            add(headerPanel, BorderLayout.NORTH);
            
            // Days of week
            JPanel daysOfWeekPanel = createDaysOfWeekPanel();
            
            // Days grid container
            daysContainer = new JPanel();
            daysContainer.setOpaque(false);
            daysContainer.setLayout(new GridBagLayout());
            // CRITICAL: Set preferred size for days container
            daysContainer.setPreferredSize(new Dimension(350, 280));
            
            // Combine days of week and days grid
            JPanel calendarBody = new JPanel(new BorderLayout(0, 10));
            calendarBody.setOpaque(false);
            calendarBody.add(daysOfWeekPanel, BorderLayout.NORTH);
            calendarBody.add(daysContainer, BorderLayout.CENTER);
            
            add(calendarBody, BorderLayout.CENTER);
            
            updateCalendar();
        }
        
        private JPanel createHeaderPanel() {
            JPanel panel = new JPanel(new BorderLayout(10, 0));
            panel.setOpaque(false);
            panel.setPreferredSize(new Dimension(340, 40));
            
            // Previous button
            JButton prevButton = createNavButton("◄");
            prevButton.addActionListener(e -> {
                calendar.add(Calendar.MONTH, -1);
                updateCalendar();
            });
            
            // Next button
            JButton nextButton = createNavButton("►");
            nextButton.addActionListener(e -> {
                calendar.add(Calendar.MONTH, 1);
                updateCalendar();
            });
            
            // Month/Year label
            monthYearLabel = new JLabel();
            monthYearLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            monthYearLabel.setHorizontalAlignment(SwingConstants.CENTER);
            monthYearLabel.setForeground(new Color(50, 50, 50));
            
            panel.add(prevButton, BorderLayout.WEST);
            panel.add(monthYearLabel, BorderLayout.CENTER);
            panel.add(nextButton, BorderLayout.EAST);
            
            return panel;
        }
        
        private JButton createNavButton(String text) {
            JButton button = new JButton(text);
            button.setFont(new Font("Segoe UI", Font.PLAIN, 20));
            button.setForeground(new Color(100, 100, 100));
            button.setBackground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setContentAreaFilled(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            button.setPreferredSize(new Dimension(50, 40));
            button.setMinimumSize(new Dimension(50, 40));
            
            button.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    button.setForeground(new Color(66, 133, 244));
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    button.setForeground(new Color(100, 100, 100));
                }
            });
            
            return button;
        }
        
        private JPanel createDaysOfWeekPanel() {
            JPanel panel = new JPanel();
            panel.setOpaque(false);
            panel.setLayout(new GridBagLayout());
            panel.setPreferredSize(new Dimension(350, 35));
            
            String[] daysOfWeek = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridy = 0;
            gbc.weightx = 1.0;
            gbc.weighty = 1.0;
            gbc.fill = GridBagConstraints.BOTH;
            
            for (int i = 0; i < 7; i++) {
                gbc.gridx = i;
                JLabel label = new JLabel(daysOfWeek[i], SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 13));
                label.setForeground(new Color(100, 100, 100));
                // CRITICAL: Set preferred size for day labels
                label.setPreferredSize(new Dimension(48, 35));
                panel.add(label, gbc);
            }
            
            return panel;
        }
        
        private void updateCalendar() {
            // Update month/year label
            SimpleDateFormat headerFormat = new SimpleDateFormat("MMMM yyyy");
            monthYearLabel.setText(headerFormat.format(calendar.getTime()));
            
            // Clear days container
            daysContainer.removeAll();
            
            // Get calendar data
            Calendar tempCal = (Calendar) calendar.clone();
            tempCal.set(Calendar.DAY_OF_MONTH, 1);
            int firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK) - 1;
            int daysInMonth = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH);
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weightx = 1.0;
            gbc.weighty = 1.0;
            gbc.insets = new Insets(4, 4, 4, 4); // Spacing between buttons
            
            int row = 0;
            int col = firstDayOfWeek;
            
            // Add day buttons
            for (int day = 1; day <= daysInMonth; day++) {
                gbc.gridx = col;
                gbc.gridy = row;
                
                final int currentDay = day;
                DayButton dayButton = new DayButton(String.valueOf(day));
                
                // Highlight selected date
                if (day == selectedDate.get(Calendar.DAY_OF_MONTH) &&
                    calendar.get(Calendar.MONTH) == selectedDate.get(Calendar.MONTH) &&
                    calendar.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR)) {
                    dayButton.setSelected(true);
                }
                
                dayButton.addActionListener(e -> {
                    selectedDate.set(Calendar.YEAR, calendar.get(Calendar.YEAR));
                    selectedDate.set(Calendar.MONTH, calendar.get(Calendar.MONTH));
                    selectedDate.set(Calendar.DAY_OF_MONTH, currentDay);
                    dateField.setText(dateFormat.format(selectedDate.getTime()));
                    
                    // Close the calendar
                    calendarDialog.dispose();
                    
                    // Fire property change for date selection
                    firePropertyChange("date", null, selectedDate.getTime());
                });
                
                daysContainer.add(dayButton, gbc);
                
                col++;
                if (col > 6) {
                    col = 0;
                    row++;
                }
            }
            
            daysContainer.revalidate();
            daysContainer.repaint();
        }
    }
    
    // Day button - WITH PROPER SIZING AND NO TEXT CLIPPING
    private class DayButton extends JButton {
        
        private boolean selected = false;
        private Color hoverColor = new Color(240, 240, 240);
        private Color selectedColor = new Color(66, 133, 244);
        
        public DayButton(String day) {
            super(day);
            
            // CRITICAL: Set all size properties
            setFont(new Font("Segoe UI", Font.PLAIN, 15));
            setForeground(new Color(60, 60, 60));
            setBackground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            // CRITICAL: Larger size to prevent ellipsis
            Dimension buttonSize = new Dimension(48, 42);
            setPreferredSize(buttonSize);
            setMinimumSize(buttonSize);
            setMaximumSize(buttonSize);
            
            // CRITICAL: Ensure text is centered
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);
            
            // CRITICAL: Remove any margin/insets
            setMargin(new Insets(0, 0, 0, 0));
            
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (!selected) {
                        setBackground(hoverColor);
                        repaint();
                    }
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    if (!selected) {
                        setBackground(Color.WHITE);
                        repaint();
                    }
                }
            });
        }
        
        public void setSelected(boolean selected) {
            this.selected = selected;
            if (selected) {
                setBackground(selectedColor);
                setForeground(Color.WHITE);
            }
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            // Draw background
            if (selected) {
                g2.setColor(selectedColor);
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
            } else if (getBackground() != null && !getBackground().equals(Color.WHITE)) {
                g2.setColor(getBackground());
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
            }
            
            g2.dispose();
            super.paintComponent(g);
        }
    }
    
    // Public methods
    public Date getSelectedDate() {
        return selectedDate.getTime();
    }
    
    public void setSelectedDate(Date date) {
        if (date != null) {
            selectedDate.setTime(date);
            dateField.setText(dateFormat.format(date));
            repaint();
        }
    }
    
    public void setDateFormat(String pattern) {
        this.dateFormat = new SimpleDateFormat(pattern);
        dateField.setText(dateFormat.format(selectedDate.getTime()));
    }
    
    public String getDateFormatPattern() {
        return dateFormat.toPattern();
    }
    
    // Getters and Setters
    public Color getBackgroundColor() {
        return backgroundColor;
    }
    
    public void setBackgroundColor(Color backgroundColor) {
        this.backgroundColor = backgroundColor;
        repaint();
    }
    
    public Color getFocusBackgroundColor() {
        return focusBackgroundColor;
    }
    
    public void setFocusBackgroundColor(Color focusBackgroundColor) {
        this.focusBackgroundColor = focusBackgroundColor;
        repaint();
    }
    
    public Color getBorderColor() {
        return borderColor;
    }
    
    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }
    
    public Color getFocusBorderColor() {
        return focusBorderColor;
    }
    
    public void setFocusBorderColor(Color focusBorderColor) {
        this.focusBorderColor = focusBorderColor;
        repaint();
    }
    
    public int getCornerRadius() {
        return cornerRadius;
    }
    
    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        repaint();
    }
    
    public int getBorderThickness() {
        return borderThickness;
    }
    
    public void setBorderThickness(int borderThickness) {
        this.borderThickness = borderThickness;
        repaint();
    }
}