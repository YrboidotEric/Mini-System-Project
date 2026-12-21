import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class CalendarPanel extends JPanel {
    private static final String REQUESTS_FILE = "requests.txt";
    private static final Color RTU_NAVY = new Color(22, 47, 101);
    private static final Color RTU_GOLD = new Color(255, 204, 0);
    private static final Color RTU_GOLD_TEXT = new Color(255, 204, 0);
    private static final Color RTU_CREAM = new Color(242, 236, 215);

    private JLabel monthLabel;
    private JPanel calendarGrid;
    private Calendar calendar;
    private List<EventData> eventDataList;
    private JWindow tooltipWindow;

    public CalendarPanel() {
        setLayout(new BorderLayout());
        setBackground(RTU_NAVY);
        setOpaque(true);

        calendar = Calendar.getInstance();
        eventDataList = new ArrayList<>();
        tooltipWindow = new JWindow();
        tooltipWindow.setAlwaysOnTop(true);

        loadEventData();
        add(createHeaderPanel(), BorderLayout.NORTH);

        calendarGrid = new JPanel(new GridLayout(0, 7, 5, 5));
        calendarGrid.setBackground(RTU_NAVY);
        calendarGrid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(calendarGrid, BorderLayout.CENTER);

        updateCalendar();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(RTU_NAVY);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        monthLabel = new JLabel();
        monthLabel.setFont(new Font("Bahnschrift", Font.BOLD, 22));
        monthLabel.setForeground(Color.WHITE);
        monthLabel.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(monthLabel, BorderLayout.CENTER);

        JButton prevButton = createStyledButton("<");
        JButton todayButton = createStyledButton("Today");
        JButton nextButton = createStyledButton(">");

        prevButton.addActionListener(e -> {
            hideTooltip();
            calendar.add(Calendar.MONTH, -1);
            updateCalendar();
        });
        todayButton.addActionListener(e -> {
            hideTooltip();
            calendar = Calendar.getInstance();
            updateCalendar();
        });
        nextButton.addActionListener(e -> {
            hideTooltip();
            calendar.add(Calendar.MONTH, 1);
            updateCalendar();
        });

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        navPanel.setBackground(RTU_NAVY);
        navPanel.add(prevButton);
        navPanel.add(todayButton);
        navPanel.add(nextButton);
        headerPanel.add(navPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private void addDayNames() {
        String[] dayNames = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String day : dayNames) {
            JLabel dayLabel = new JLabel(day, SwingConstants.CENTER);
            dayLabel.setFont(new Font("Bahnschrift", Font.BOLD, 16));
            dayLabel.setForeground(RTU_GOLD_TEXT);
            calendarGrid.add(dayLabel);
        }
    }

    private void loadEventData() {
        eventDataList.clear();
        File file = new File(REQUESTS_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 13 && parts[12].trim().equalsIgnoreCase("Approved")) {
                    String[] dateParts = parts[8].trim().split("/");
                    if (dateParts.length == 3) {
                        int day = Integer.parseInt(dateParts[0].trim());
                        int month = Integer.parseInt(dateParts[1].trim()) - 1;
                        int year = Integer.parseInt(dateParts[2].trim());
                        String eventName = parts[11].trim();
                        String startTime = parts[9].trim();
                        String endTime = parts[10].trim();
                        String venue = parts[7].trim();
                        eventDataList.add(new EventData(day, month, year, eventName, startTime, endTime, venue));
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error reading event data: " + e.getMessage());
        }
    }

    private void updateCalendar() {
        calendarGrid.removeAll();
        addDayNames();

        SimpleDateFormat sdf = new SimpleDateFormat("MMMM yyyy");
        monthLabel.setText(sdf.format(calendar.getTime()));

        Calendar tempCalendar = (Calendar) calendar.clone();
        tempCalendar.set(Calendar.DAY_OF_MONTH, 1);

        int currentYear = calendar.get(Calendar.YEAR);
        int currentMonth = calendar.get(Calendar.MONTH);
        int firstDayOfWeek = tempCalendar.get(Calendar.DAY_OF_WEEK);
        int daysInMonth = tempCalendar.getActualMaximum(Calendar.DAY_OF_MONTH);

        // Previous month filler days
        tempCalendar.add(Calendar.DAY_OF_MONTH, -(firstDayOfWeek - 1));
        for (int i = 1; i < firstDayOfWeek; i++) {
            addDayLabel(tempCalendar.getTime(), true, false);
            tempCalendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        // Current month days
        for (int i = 0; i < daysInMonth; i++) {
            boolean hasEvent = hasEventOnDate(tempCalendar.get(Calendar.DAY_OF_MONTH), currentMonth, currentYear);
            addDayLabel(tempCalendar.getTime(), false, hasEvent);
            tempCalendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        // Next month filler days
        int remainingDays = 42 - (firstDayOfWeek - 1 + daysInMonth);
        for (int i = 0; i < remainingDays; i++) {
            addDayLabel(tempCalendar.getTime(), true, false);
            tempCalendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        calendarGrid.revalidate();
        calendarGrid.repaint();
    }

    private void addDayLabel(java.util.Date date, boolean isGrayedOut, boolean hasEvent) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        int dayOfMonth = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH);
        int year = cal.get(Calendar.YEAR);

        Calendar today = Calendar.getInstance();
        boolean isToday = dayOfMonth == today.get(Calendar.DAY_OF_MONTH)
                && month == today.get(Calendar.MONTH)
                && year == today.get(Calendar.YEAR);

        JLabel dayLabel = new JLabel(String.valueOf(dayOfMonth), SwingConstants.CENTER);
        dayLabel.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        dayLabel.setOpaque(true);

        if (hasEvent) {
            // Solid yellow box for appointed dates
            dayLabel.setBackground(RTU_GOLD);
            dayLabel.setForeground(RTU_NAVY);
            dayLabel.setBorder(BorderFactory.createLineBorder(isToday ? Color.WHITE : RTU_NAVY, 2));
            dayLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else if (isGrayedOut) {
            dayLabel.setForeground(Color.LIGHT_GRAY);
            dayLabel.setBackground(RTU_CREAM);
        } else {
            dayLabel.setForeground(Color.BLACK);
            dayLabel.setBackground(RTU_CREAM);
            if (isToday) {
                dayLabel.setBorder(BorderFactory.createLineBorder(RTU_NAVY, 3));
            }
        }

        if (hasEvent) {
            List<EventData> events = getEventsForDate(dayOfMonth, month, year);
            dayLabel.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    showTooltip(dayLabel, events);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hideTooltip();
                }
            });
        }

        calendarGrid.add(dayLabel);
    }

    private void showTooltip(JLabel source, List<EventData> events) {
        if (!source.isShowing()) return;

        JPanel tooltipPanel = new JPanel();
        tooltipPanel.setLayout(new BoxLayout(tooltipPanel, BoxLayout.Y_AXIS));
        tooltipPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RTU_NAVY, 2),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        tooltipPanel.setBackground(RTU_CREAM);

        JLabel title = new JLabel("Scheduled Events:");
        title.setFont(new Font("Bahnschrift", Font.BOLD, 14));
        title.setForeground(RTU_NAVY);
        tooltipPanel.add(title);
        tooltipPanel.add(Box.createVerticalStrut(4));

        for (EventData event : events) {
            JLabel eventLabel = new JLabel("<html><b>" + event.eventName + "</b><br>"
                    + "Time: " + event.startTime + " - " + event.endTime + "<br>"
                    + "Venue: " + event.venue + "</html>");
            eventLabel.setFont(new Font("Bahnschrift", Font.PLAIN, 12));
            eventLabel.setForeground(Color.BLACK);
            tooltipPanel.add(eventLabel);
            tooltipPanel.add(Box.createVerticalStrut(6));
        }

        tooltipWindow.getContentPane().removeAll();
        tooltipWindow.getContentPane().add(tooltipPanel);
        tooltipWindow.pack();

        Point location = source.getLocationOnScreen();
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int x = Math.min(location.x, screen.width - tooltipWindow.getWidth() - 10);
        int y = Math.min(location.y + source.getHeight() + 2, screen.height - tooltipWindow.getHeight() - 10);
        tooltipWindow.setLocation(x, y);
        tooltipWindow.setVisible(true);
        tooltipWindow.toFront();
    }

    private void hideTooltip() {
        tooltipWindow.setVisible(false);
    }

    private List<EventData> getEventsForDate(int day, int month, int year) {
        List<EventData> events = new ArrayList<>();
        for (EventData event : eventDataList) {
            if (event.day == day && event.month == month && event.year == year) {
                events.add(event);
            }
        }
        return events;
    }

    private boolean hasEventOnDate(int day, int month, int year) {
        return !getEventsForDate(day, month, year).isEmpty();
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Bahnschrift", Font.BOLD, 15));
        button.setBackground(new Color(232, 175, 48));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        return button;
    }

    public void refreshCalendar() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                loadEventData();
                return null;
            }

            @Override
            protected void done() {
                updateCalendar();
            }
        }.execute();
    }

    public void forceRefresh() {
        EventQueue.invokeLater(() -> {
            loadEventData();
            updateCalendar();
        });
    }

    private static class EventData {
        final int day, month, year;
        final String eventName, startTime, endTime, venue;

        public EventData(int day, int month, int year, String eventName, String startTime, String endTime, String venue) {
            this.day = day;
            this.month = month;
            this.year = year;
            this.eventName = eventName;
            this.startTime = startTime;
            this.endTime = endTime;
            this.venue = venue;
        }
    }
}