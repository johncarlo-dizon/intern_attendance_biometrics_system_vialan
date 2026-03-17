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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Modern time picker component
 */
public class ModernTimePicker extends JPanel {
    
    private Color backgroundColor = Color.WHITE;
    private Color focusBackgroundColor = Color.WHITE;
    private Color borderColor = new Color(220, 220, 220);
    private Color focusBorderColor = new Color(66, 133, 244);
    private int cornerRadius = 8;
    private boolean isFocused = false;
    private int borderThickness = 1;
    
    private JTextField timeField;
    private LocalTime selectedTime;
    private DateTimeFormatter timeFormat;
    private JDialog timeDialog;
    private boolean use24HourFormat;
    
    public ModernTimePicker() {
        this(false); // Default to 12-hour format
    }
    
    public ModernTimePicker(boolean use24HourFormat) {
        this.use24HourFormat = use24HourFormat;
        this.timeFormat = DateTimeFormatter.ofPattern(use24HourFormat ? "HH:mm" : "hh:mm a");
        this.selectedTime = LocalTime.now();
        init();
    }
    
    private void init() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setPreferredSize(new Dimension(200, 40));
        
        // Time text field
        timeField = new JTextField();
        timeField.setEditable(false);
        timeField.setOpaque(false);
        timeField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        timeField.setForeground(new Color(50, 50, 50));
        timeField.setBorder(new EmptyBorder(10, 15, 10, 40));
        timeField.setCursor(new Cursor(Cursor.HAND_CURSOR));
        timeField.setText(selectedTime.format(timeFormat));
        
        // Clock button (icon)
        JButton clockButton = new ClockButton();
        clockButton.addActionListener(e -> showTimePicker());
        
        // Add components
        add(timeField, BorderLayout.CENTER);
        add(clockButton, BorderLayout.EAST);
        
        // Focus listener
        timeField.addFocusListener(new FocusAdapter() {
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
        
        // Click listener to show time picker
        timeField.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showTimePicker();
            }
        });
    }
    
    private void showTimePicker() {
        if (timeDialog != null && timeDialog.isVisible()) {
            return;
        }
        
        TimePickerPanel timePickerPanel = new TimePickerPanel();
        
        // Create dialog
        timeDialog = new JDialog();
        timeDialog.setUndecorated(true);
        timeDialog.setModal(true);
        
        // Position below the time picker
        java.awt.Point location = getLocationOnScreen();
        timeDialog.setLocation(location.x, location.y + getHeight() + 5);
        timeDialog.add(timePickerPanel);
        timeDialog.pack();
        
        // Close on focus loss
        timeDialog.addWindowFocusListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowLostFocus(java.awt.event.WindowEvent e) {
                timeDialog.dispose();
            }
        });
        
        timeDialog.setVisible(true);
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
    
    // Clock button
    private class ClockButton extends JButton {
        
        public ClockButton() {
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
            
            // Draw clock icon
            g2.setColor(new Color(100, 100, 100));
            g2.setStroke(new java.awt.BasicStroke(2));
            
            // Clock circle
            g2.drawOval(x, y, size, size);
            
            // Clock hands
            int centerX = x + size / 2;
            int centerY = y + size / 2;
            
            // Hour hand
            g2.drawLine(centerX, centerY, centerX + 3, centerY - 4);
            
            // Minute hand
            g2.drawLine(centerX, centerY, centerX + 5, centerY + 2);
            
            g2.dispose();
        }
    }
    
    // Time picker panel
    private class TimePickerPanel extends JPanel {
        
        private JLabel hourLabel;
        private JLabel minuteLabel;
        private JLabel amPmLabel;
        private JPanel hourPanel;
        private JPanel minutePanel;
        private JPanel amPmPanel;
        
        private int selectedHour;
        private int selectedMinute;
        private String selectedAmPm = "AM";
        
        public TimePickerPanel() {
            if (use24HourFormat) {
                selectedHour = selectedTime.getHour();
            } else {
                selectedHour = selectedTime.getHour() % 12;
                if (selectedHour == 0) selectedHour = 12;
                selectedAmPm = selectedTime.getHour() >= 12 ? "PM" : "AM";
            }
            selectedMinute = selectedTime.getMinute();
            
            setBackground(Color.WHITE);
            setBorder(javax.swing.BorderFactory.createCompoundBorder(
                new javax.swing.border.LineBorder(new Color(200, 200, 200), 1),
                new EmptyBorder(20, 20, 20, 20)
            ));
            
            setLayout(new BorderLayout(0, 15));
            setPreferredSize(new Dimension(use24HourFormat ? 280 : 350, 380));
            
            // Header
            JPanel headerPanel = createHeaderPanel();
            add(headerPanel, BorderLayout.NORTH);
            
            // Time selector
            JPanel selectorPanel = createSelectorPanel();
            add(selectorPanel, BorderLayout.CENTER);
            
            // Buttons
            JPanel buttonPanel = createButtonPanel();
            add(buttonPanel, BorderLayout.SOUTH);
        }
        
        private JPanel createHeaderPanel() {
            JPanel panel = new JPanel(new BorderLayout());
            panel.setOpaque(false);
            
            JLabel titleLabel = new JLabel("Select Time");
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            titleLabel.setForeground(new Color(50, 50, 50));
            
            panel.add(titleLabel, BorderLayout.WEST);
            
            return panel;
        }
        
        private JPanel createSelectorPanel() {
            JPanel panel = new JPanel();
            panel.setOpaque(false);
            panel.setLayout(new GridBagLayout());
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.BOTH;
            
            // Hour label
            gbc.gridx = 0;
            gbc.gridy = 0;
            hourLabel = new JLabel(String.format("%02d", selectedHour), SwingConstants.CENTER);
            hourLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
            hourLabel.setForeground(new Color(66, 133, 244));
            panel.add(hourLabel, gbc);
            
            // Colon
            gbc.gridx = 1;
            JLabel colonLabel = new JLabel(":", SwingConstants.CENTER);
            colonLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
            colonLabel.setForeground(new Color(50, 50, 50));
            panel.add(colonLabel, gbc);
            
            // Minute label
            gbc.gridx = 2;
            minuteLabel = new JLabel(String.format("%02d", selectedMinute), SwingConstants.CENTER);
            minuteLabel.setFont(new Font("Segoe UI", Font.BOLD, 48));
            minuteLabel.setForeground(new Color(66, 133, 244));
            panel.add(minuteLabel, gbc);
            
            // AM/PM label (if 12-hour format)
            if (!use24HourFormat) {
                gbc.gridx = 3;
                amPmLabel = new JLabel(selectedAmPm, SwingConstants.CENTER);
                amPmLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
                amPmLabel.setForeground(new Color(66, 133, 244));
                panel.add(amPmLabel, gbc);
            }
            
            // Hour selector
            gbc.gridx = 0;
            gbc.gridy = 1;
            gbc.weighty = 1.0;
            hourPanel = createScrollableSelector(use24HourFormat ? 24 : 12, selectedHour, true);
            panel.add(hourPanel, gbc);
            
            // Minute selector
            gbc.gridx = 2;
            minutePanel = createScrollableSelector(60, selectedMinute, false);
            panel.add(minutePanel, gbc);
            
            // AM/PM selector (if 12-hour format)
            if (!use24HourFormat) {
                gbc.gridx = 3;
                amPmPanel = createAmPmSelector();
                panel.add(amPmPanel, gbc);
            }
            
            return panel;
        }
        
        private JPanel createScrollableSelector(int max, int selected, boolean isHour) {
            JPanel container = new JPanel();
            container.setLayout(new BorderLayout());
            container.setOpaque(false);
            container.setPreferredSize(new Dimension(80, 200));
            
            JPanel itemsPanel = new JPanel();
            itemsPanel.setLayout(new GridBagLayout());
            itemsPanel.setOpaque(false);
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            
            int start = isHour && !use24HourFormat ? 1 : 0;
            
            for (int i = start; i < (isHour && !use24HourFormat ? max + 1 : max); i++) {
                gbc.gridy = i - start;
                final int value = i;
                
                TimeButton button = new TimeButton(String.format("%02d", i));
                button.setSelected(i == selected);
                
                button.addActionListener(e -> {
                    if (isHour) {
                        selectedHour = value;
                        hourLabel.setText(String.format("%02d", value));
                        updateSelection(hourPanel, value - start);
                    } else {
                        selectedMinute = value;
                        minuteLabel.setText(String.format("%02d", value));
                        updateSelection(minutePanel, value);
                    }
                });
                
                itemsPanel.add(button, gbc);
            }
            
            JScrollPane scrollPane = new JScrollPane(itemsPanel);
            scrollPane.setOpaque(false);
            scrollPane.getViewport().setOpaque(false);
            scrollPane.setBorder(null);
            scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
            
            container.add(scrollPane, BorderLayout.CENTER);
            
            return container;
        }
        
        private JPanel createAmPmSelector() {
            JPanel container = new JPanel();
            container.setLayout(new GridBagLayout());
            container.setOpaque(false);
            container.setPreferredSize(new Dimension(80, 200));
            
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = 0;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1.0;
            gbc.insets = new Insets(5, 0, 5, 0);
            
            // AM button
            gbc.gridy = 0;
            TimeButton amButton = new TimeButton("AM");
            amButton.setSelected(selectedAmPm.equals("AM"));
            amButton.addActionListener(e -> {
                selectedAmPm = "AM";
                amPmLabel.setText("AM");
                updateSelection(amPmPanel, 0);
            });
            container.add(amButton, gbc);
            
            // PM button
            gbc.gridy = 1;
            TimeButton pmButton = new TimeButton("PM");
            pmButton.setSelected(selectedAmPm.equals("PM"));
            pmButton.addActionListener(e -> {
                selectedAmPm = "PM";
                amPmLabel.setText("PM");
                updateSelection(amPmPanel, 1);
            });
            container.add(pmButton, gbc);
            
            return container;
        }
        
        private void updateSelection(JPanel panel, int selectedIndex) {
            if (panel == null) return;
            
            JScrollPane scrollPane = (JScrollPane) panel.getComponent(0);
            JPanel itemsPanel = (JPanel) scrollPane.getViewport().getView();
            
            for (int i = 0; i < itemsPanel.getComponentCount(); i++) {
                if (itemsPanel.getComponent(i) instanceof TimeButton) {
                    TimeButton button = (TimeButton) itemsPanel.getComponent(i);
                    button.setSelected(i == selectedIndex);
                }
            }
        }
        
        private JPanel createButtonPanel() {
            JPanel panel = new JPanel();
            panel.setOpaque(false);
            panel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
            
            // Cancel button
            JButton cancelButton = new JButton("Cancel");
            cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            cancelButton.setForeground(new Color(100, 100, 100));
            cancelButton.setBackground(Color.WHITE);
            cancelButton.setFocusPainted(false);
            cancelButton.setBorderPainted(false);
            cancelButton.setContentAreaFilled(false);
            cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            cancelButton.setPreferredSize(new Dimension(80, 35));
            cancelButton.addActionListener(e -> timeDialog.dispose());
            
            // OK button
            JButton okButton = new JButton("OK");
            okButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
            okButton.setForeground(Color.WHITE);
            okButton.setBackground(new Color(66, 133, 244));
            okButton.setFocusPainted(false);
            okButton.setBorderPainted(false);
            okButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            okButton.setPreferredSize(new Dimension(80, 35));
            okButton.setOpaque(true);
            
            okButton.addActionListener(e -> {
                if (use24HourFormat) {
                    selectedTime = LocalTime.of(selectedHour, selectedMinute);
                } else {
                    int hour24 = selectedHour;
                    if (selectedAmPm.equals("PM") && selectedHour != 12) {
                        hour24 += 12;
                    } else if (selectedAmPm.equals("AM") && selectedHour == 12) {
                        hour24 = 0;
                    }
                    selectedTime = LocalTime.of(hour24, selectedMinute);
                }
                
                timeField.setText(selectedTime.format(timeFormat));
                timeDialog.dispose();
                
                // Fire property change
                firePropertyChange("time", null, selectedTime);
            });
            
            panel.add(cancelButton);
            panel.add(okButton);
            
            return panel;
        }
    }
    
    // Time button
    private class TimeButton extends JButton {
        
        private boolean selected = false;
        private Color hoverColor = new Color(240, 240, 240);
        private Color selectedColor = new Color(66, 133, 244);
        
        public TimeButton(String text) {
            super(text);
            
            setFont(new Font("Segoe UI", Font.PLAIN, 16));
            setForeground(new Color(60, 60, 60));
            setBackground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            Dimension buttonSize = new Dimension(70, 40);
            setPreferredSize(buttonSize);
            setMinimumSize(buttonSize);
            setMaximumSize(buttonSize);
            
            setHorizontalAlignment(SwingConstants.CENTER);
            setVerticalAlignment(SwingConstants.CENTER);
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
            } else {
                setBackground(Color.WHITE);
                setForeground(new Color(60, 60, 60));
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
                g2.fillRoundRect(4, 2, getWidth() - 8, getHeight() - 4, 8, 8);
            } else if (getBackground() != null && !getBackground().equals(Color.WHITE)) {
                g2.setColor(getBackground());
                g2.fillRoundRect(4, 2, getWidth() - 8, getHeight() - 4, 8, 8);
            }
            
            g2.dispose();
            super.paintComponent(g);
        }
    }
    
    // Public methods
    public LocalTime getSelectedTime() {
        return selectedTime;
    }
    
    public void setSelectedTime(LocalTime time) {
        if (time != null) {
            selectedTime = time;
            timeField.setText(time.format(timeFormat));
            repaint();
        }
    }
    
    public void setTimeFormat(boolean use24Hour) {
        this.use24HourFormat = use24Hour;
        this.timeFormat = DateTimeFormatter.ofPattern(use24Hour ? "HH:mm" : "hh:mm a");
        timeField.setText(selectedTime.format(timeFormat));
    }
    
    public boolean isUse24HourFormat() {
        return use24HourFormat;
    }
    
    // Getters and Setters (same as ModernDateChooser)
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