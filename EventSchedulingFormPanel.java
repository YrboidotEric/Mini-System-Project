import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Calendar;

public class EventSchedulingFormPanel extends JPanel {
    private static final String REQUESTS_FILE = "requests.txt";
    private static final String STUDENT_ID_PLACEHOLDER = "20xx-xxxxxx";
    private static final Color RTU_NAVY = new Color(22, 47, 101);
    private static final Color RTU_NAVY_HOVER = new Color(36, 70, 140);
    private static final Color RTU_GOLD = new Color(232, 175, 48);
    private static final Color RTU_CREAM = new Color(242, 236, 215);

    private JTextField nameField, programField, studentIdField, emailField;
    private JComboBox<String> branchComboBox, programComboBox;
    private JTextField venueField, purposeField;
    private JComboBox<String> dayComboBox, monthComboBox, yearComboBox;
    private JComboBox<String> startHourComboBox, startMinuteComboBox, startAmPmComboBox;
    private JComboBox<String> endHourComboBox, endMinuteComboBox, endAmPmComboBox;
    private JPanel formPanel;
    private CardLayout cardLayout;
    private JPanel cardPanel;
    private EventRequestTablePanel tablePanel;

    public EventSchedulingFormPanel(JPanel formPanel, EventRequestTablePanel tablePanel) {
        this.formPanel = formPanel;
        this.tablePanel = tablePanel;
        setBackground(RTU_CREAM);
        setOpaque(true);
        setLayout(new BorderLayout());

        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);

        cardPanel.add(createStudentInfoPanel(), "STUDENT_INFO");
        cardPanel.add(createEventDetailsPanel(), "EVENT_DETAILS");

        add(cardPanel, BorderLayout.CENTER);
    }

    private JPanel createStudentInfoPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(RTU_CREAM);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 20, 12, 20);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel("Student Information");
        titleLabel.setFont(new Font("Bahnschrift", Font.BOLD, 24));
        titleLabel.setForeground(RTU_NAVY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        nameField = addFormRow(panel, gbc, "Name:", 30);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createLabel("College:"), gbc);
        gbc.gridx = 1;
        String[] colleges = {
                "CEA-College of Engineering and Architecture",
                "ICS-Institute of Computer Studies",
                "CBEA-College of Business, Entrepreneurship and Accountancy",
                "CED-College of Education",
                "CAS-College of Arts and Sciences",
                "IHK-Institute of Human Kinetics"
        };
        programComboBox = new JComboBox<>(colleges);
        programComboBox.setFont(new Font("Bahnschrift", Font.PLAIN, 16));
        panel.add(programComboBox, gbc);

        programField = addFormRow(panel, gbc, "Program:", 30);

        // Student ID with grey placeholder text
        studentIdField = addFormRow(panel, gbc, "Student ID:", 30);
        setPlaceholder(studentIdField, STUDENT_ID_PLACEHOLDER);

        emailField = addFormRow(panel, gbc, "Email:", 30);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createLabel("Branch:"), gbc);
        gbc.gridx = 1;
        branchComboBox = new JComboBox<>(new String[]{"RTU Boni", "RTU Pasig"});
        branchComboBox.setFont(new Font("Bahnschrift", Font.PLAIN, 16));
        panel.add(branchComboBox, gbc);

        JButton nextButton = createActionButton("Next");
        JButton logsButton = createActionButton("Logs");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(nextButton);
        buttonPanel.add(logsButton);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(buttonPanel, gbc);

        nextButton.addActionListener(e -> cardLayout.show(cardPanel, "EVENT_DETAILS"));
        logsButton.addActionListener(e -> {
            tablePanel.refreshTable();
            ((CardLayout) formPanel.getLayout()).show(formPanel, "TABLE");
        });

        return panel;
    }

    private JPanel createEventDetailsPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(RTU_CREAM);

        // Top bar with circular back button
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 15));
        topBar.setBackground(RTU_CREAM);
        JButton backButton = createCircularBackButton();
        backButton.setToolTipText("Back to Student Information");
        backButton.addActionListener(e -> cardLayout.show(cardPanel, "STUDENT_INFO"));
        topBar.add(backButton);
        wrapper.add(topBar, BorderLayout.NORTH);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(RTU_CREAM);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(14, 14, 14, 14);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel titleLabel = new JLabel("Event Details");
        titleLabel.setFont(new Font("Bahnschrift", Font.BOLD, 24));
        titleLabel.setForeground(RTU_NAVY);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        // Venue
        gbc.gridy++;
        gbc.gridwidth = 1;
        panel.add(createLabel("Venue:"), gbc);
        gbc.gridx = 1;
        venueField = new JTextField(28);
        venueField.setFont(new Font("Bahnschrift", Font.PLAIN, 16));
        panel.add(venueField, gbc);

        // Neat Date Row: Month  Day  Year
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createLabel("Date:"), gbc);
        gbc.gridx = 1;
        monthComboBox = new JComboBox<>(new String[]{
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
        });
        monthComboBox.setFont(new Font("Bahnschrift", Font.PLAIN, 15));
        monthComboBox.addActionListener(e -> updateDays());

        dayComboBox = new JComboBox<>();
        dayComboBox.setFont(new Font("Bahnschrift", Font.PLAIN, 15));

        yearComboBox = new JComboBox<>();
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        for (int year = currentYear; year <= currentYear + 5; year++) {
            yearComboBox.addItem(String.valueOf(year));
        }
        yearComboBox.setFont(new Font("Bahnschrift", Font.PLAIN, 15));
        yearComboBox.addActionListener(e -> updateDays());

        JPanel dateRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        dateRow.setOpaque(false);
        dateRow.add(monthComboBox);
        dateRow.add(dayComboBox);
        dateRow.add(yearComboBox);
        panel.add(dateRow, gbc);

        // Neat Start Time Row: HH : MM AM/PM
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createLabel("Start Time:"), gbc);
        gbc.gridx = 1;
        startHourComboBox = createNumberCombo(1, 12);
        startMinuteComboBox = createNumberCombo(0, 59);
        startAmPmComboBox = new JComboBox<>(new String[]{"AM", "PM"});
        startAmPmComboBox.setFont(new Font("Bahnschrift", Font.PLAIN, 15));
        panel.add(createTimeRow(startHourComboBox, startMinuteComboBox, startAmPmComboBox), gbc);

        // Neat End Time Row: HH : MM AM/PM
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createLabel("End Time:"), gbc);
        gbc.gridx = 1;
        endHourComboBox = createNumberCombo(1, 12);
        endMinuteComboBox = createNumberCombo(0, 59);
        endAmPmComboBox = new JComboBox<>(new String[]{"AM", "PM"});
        endAmPmComboBox.setFont(new Font("Bahnschrift", Font.PLAIN, 15));
        panel.add(createTimeRow(endHourComboBox, endMinuteComboBox, endAmPmComboBox), gbc);

        // Purpose
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createLabel("Purpose:"), gbc);
        gbc.gridx = 1;
        purposeField = new JTextField(28);
        purposeField.setFont(new Font("Bahnschrift", Font.PLAIN, 16));
        panel.add(purposeField, gbc);

        // Submit Button
        JButton submitButton = createActionButton("Submit");
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(submitButton, gbc);

        submitButton.addActionListener(e -> {
            String error = validateForm();
            if (error == null) {
                if (saveRequestToFile()) {
                    JOptionPane.showMessageDialog(this, "Request submitted! Waiting for approval.");
                    clearForm();
                    cardLayout.show(cardPanel, "STUDENT_INFO");
                    tablePanel.refreshTable();
                    ((CardLayout) formPanel.getLayout()).show(formPanel, "TABLE");
                }
            } else {
                JOptionPane.showMessageDialog(this, error, "Validation Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        updateDays();
        wrapper.add(panel, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createTimeRow(JComboBox<String> hour, JComboBox<String> minute, JComboBox<String> amPm) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setOpaque(false);
        JLabel colon = new JLabel(":");
        colon.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        colon.setForeground(RTU_NAVY);
        row.add(hour);
        row.add(colon);
        row.add(minute);
        row.add(Box.createHorizontalStrut(4));
        row.add(amPm);
        return row;
    }

    private JButton createCircularBackButton() {
        JButton button = new JButton("←") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? RTU_NAVY_HOVER : RTU_NAVY);
                g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            public boolean contains(int x, int y) {
                int radius = Math.min(getWidth(), getHeight()) / 2;
                int dx = x - getWidth() / 2;
                int dy = y - getHeight() / 2;
                return dx * dx + dy * dy <= radius * radius;
            }
        };
        button.setFont(new Font("Segoe UI Symbol", Font.BOLD, 20));
        button.setForeground(Color.WHITE);
        button.setPreferredSize(new Dimension(44, 44));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void setPlaceholder(JTextField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(Color.GRAY);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder) && field.getForeground().equals(Color.GRAY)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(Color.GRAY);
                }
            }
        });
    }

    private boolean isPlaceholderActive(JTextField field, String placeholder) {
        return field.getText().equals(placeholder) && field.getForeground().equals(Color.GRAY);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Bahnschrift", Font.PLAIN, 18));
        label.setForeground(RTU_NAVY);
        return label;
    }

    private JTextField addFormRow(JPanel panel, GridBagConstraints gbc, String labelText, int columns) {
        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(createLabel(labelText), gbc);
        gbc.gridx = 1;
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Bahnschrift", Font.PLAIN, 16));
        panel.add(field, gbc);
        return field;
    }

    private JComboBox<String> createNumberCombo(int start, int end) {
        JComboBox<String> combo = new JComboBox<>();
        for (int i = start; i <= end; i++) {
            combo.addItem(String.format("%02d", i));
        }
        combo.setFont(new Font("Bahnschrift", Font.PLAIN, 15));
        return combo;
    }

    private JButton createActionButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Bahnschrift", Font.BOLD, 18));
        btn.setBackground(RTU_GOLD);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
        return btn;
    }

    private int toMinutes24Hour(String hourStr, String minStr, String amPm) {
        int hour = Integer.parseInt(hourStr) % 12;
        if ("PM".equals(amPm)) hour += 12;
        return hour * 60 + Integer.parseInt(minStr);
    }

    private String validateForm() {
        if (nameField.getText().trim().isEmpty()
                || programField.getText().trim().isEmpty()
                || isPlaceholderActive(studentIdField, STUDENT_ID_PLACEHOLDER)
                || studentIdField.getText().trim().isEmpty()
                || emailField.getText().trim().isEmpty()
                || venueField.getText().trim().isEmpty()
                || purposeField.getText().trim().isEmpty()) {
            cardLayout.show(cardPanel, "STUDENT_INFO");
            return "Please fill out all required fields.";
        }
        if (!emailField.getText().trim().contains("@")) {
            cardLayout.show(cardPanel, "STUDENT_INFO");
            return "Please enter a valid email address.";
        }
        int startMins = toMinutes24Hour(
                (String) startHourComboBox.getSelectedItem(),
                (String) startMinuteComboBox.getSelectedItem(),
                (String) startAmPmComboBox.getSelectedItem());
        int endMins = toMinutes24Hour(
                (String) endHourComboBox.getSelectedItem(),
                (String) endMinuteComboBox.getSelectedItem(),
                (String) endAmPmComboBox.getSelectedItem());
        if (endMins <= startMins) {
            return "End time must be after start time.";
        }
        return null;
    }

    private void updateDays() {
        if (yearComboBox.getSelectedItem() == null) return;
        int year = Integer.parseInt((String) yearComboBox.getSelectedItem());
        int month = monthComboBox.getSelectedIndex();
        Calendar calendar = Calendar.getInstance();
        calendar.set(year, month, 1);
        int maxDay = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        dayComboBox.removeAllItems();
        for (int day = 1; day <= maxDay; day++) {
            dayComboBox.addItem(String.format("%02d", day));
        }
    }

    private String sanitize(String input) {
        return input.trim().replace(",", ";").replace("\n", " ");
    }

    private boolean saveRequestToFile() {
        String date = dayComboBox.getSelectedItem() + "/"
                + String.format("%02d", monthComboBox.getSelectedIndex() + 1) + "/"
                + yearComboBox.getSelectedItem();
        String startTime = startHourComboBox.getSelectedItem() + ":" + startMinuteComboBox.getSelectedItem() + " " + startAmPmComboBox.getSelectedItem();
        String endTime = endHourComboBox.getSelectedItem() + ":" + endMinuteComboBox.getSelectedItem() + " " + endAmPmComboBox.getSelectedItem();

        // Keep "N/A" in column 4 (old contact slot) for compatibility with existing requests.txt rows
        String requestData = String.join(",",
                sanitize(nameField.getText()),
                sanitize(programField.getText()),
                sanitize((String) programComboBox.getSelectedItem()),
                sanitize(studentIdField.getText()),
                "N/A",
                sanitize(emailField.getText()),
                sanitize((String) branchComboBox.getSelectedItem()),
                sanitize(venueField.getText()),
                date,
                startTime,
                endTime,
                sanitize(purposeField.getText()),
                "Pending");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(REQUESTS_FILE, true))) {
            writer.write(requestData);
            writer.newLine();
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to save request: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void clearForm() {
        nameField.setText("");
        programField.setText("");
        studentIdField.setText(STUDENT_ID_PLACEHOLDER);
        studentIdField.setForeground(Color.GRAY);
        emailField.setText("");
        venueField.setText("");
        purposeField.setText("");
    }
}