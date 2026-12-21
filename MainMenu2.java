import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MainMenu2 extends JFrame {
    private static final Color RTU_NAVY = new Color(22, 47, 101);
    private static final Color RTU_NAVY_HOVER = new Color(36, 70, 140);
    private static final Color RTU_GOLD_TEXT = new Color(255, 204, 0);

    private Image backgroundImage;
    private String userType;
    private JPanel mainPanel;
    private JPanel formPanel;
    private CardLayout cardLayout;

    private CalendarPanel calendarPanel;
    private EventRequestTablePanel eventRequestTablePanel;

    public MainMenu2(String userType) {
        this.userType = userType;
        setTitle("RTU School Event Scheduling System - " + userType);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon backgroundIcon = new ImageIcon("IMG/Background.jpg");
        if (backgroundIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
            backgroundImage = backgroundIcon.getImage();
        } else {
            System.err.println("Warning: Background image not found at IMG/Background.jpg");
        }

        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    int panelWidth = getWidth();
                    int panelHeight = getHeight();
                    double imageRatio = (double) backgroundImage.getWidth(null) / backgroundImage.getHeight(null);
                    double panelRatio = (double) panelWidth / panelHeight;

                    int drawWidth, drawHeight;
                    if (panelRatio > imageRatio) {
                        drawWidth = panelWidth;
                        drawHeight = (int) (panelWidth / imageRatio);
                    } else {
                        drawHeight = panelHeight;
                        drawWidth = (int) (panelHeight * imageRatio);
                    }
                    int x = (drawWidth - panelWidth) / 2;
                    int y = (drawHeight - panelHeight) / 2;
                    g.drawImage(backgroundImage, -x, -y, drawWidth, drawHeight, null);
                } else {
                    g.setColor(RTU_NAVY);
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        backgroundPanel.setLayout(new BorderLayout());

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);

        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        mainPanel.add(createButtonPanel(), BorderLayout.WEST);

        cardLayout = new CardLayout();
        formPanel = new JPanel(cardLayout);
        formPanel.setOpaque(false);

        calendarPanel = new CalendarPanel();
        eventRequestTablePanel = new EventRequestTablePanel(userType, calendarPanel);
        EventSchedulingFormPanel schedulingFormPanel = new EventSchedulingFormPanel(formPanel, eventRequestTablePanel);

        formPanel.add(calendarPanel, "CALENDAR");
        formPanel.add(schedulingFormPanel, "FORM");
        formPanel.add(eventRequestTablePanel, "TABLE");

        // Show calendar by default instead of an empty panel
        cardLayout.show(formPanel, "CALENDAR");

        mainPanel.add(formPanel, BorderLayout.CENTER);
        backgroundPanel.add(mainPanel);
        add(backgroundPanel);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(22, 47, 101, 230));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel mainHeader = new JLabel("Welcome To RTU FairSpace!");
        mainHeader.setFont(new Font("Bahnschrift", Font.BOLD, 24));
        mainHeader.setForeground(Color.WHITE);
        mainHeader.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subHeader = new JLabel("An Automated Scheduling System For Equitable Stall and Event Management");
        subHeader.setFont(new Font("Bahnschrift", Font.PLAIN, 16));
        subHeader.setForeground(RTU_GOLD_TEXT);
        subHeader.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(mainHeader);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        headerPanel.add(subHeader);
        return headerPanel;
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 30, 40));
        buttonPanel.setBackground(new Color(232, 175, 48, 90));

        JButton calendarButton = createStyledButton("Calendar");
        JButton eventButton = userType.equals("Admin")
                ? createStyledButton("Appointments")
                : createStyledButton("Schedule an Event");
        JButton logsButton = userType.equals("Student") ? createStyledButton("View Logs") : null;
        JButton exitButton = createStyledButton("Log Out");

        Dimension buttonSize = new Dimension(200, 50);
        calendarButton.setPreferredSize(buttonSize);
        eventButton.setPreferredSize(buttonSize);
        exitButton.setPreferredSize(buttonSize);
        if (logsButton != null) logsButton.setPreferredSize(buttonSize);

        calendarButton.addActionListener(e -> {
            calendarPanel.refreshCalendar();
            cardLayout.show(formPanel, "CALENDAR");
        });

        eventButton.addActionListener(e -> {
            if (userType.equals("Admin")) {
                eventRequestTablePanel.refreshTable();
                cardLayout.show(formPanel, "TABLE");
            } else {
                cardLayout.show(formPanel, "FORM");
            }
        });

        if (logsButton != null) {
            logsButton.addActionListener(e -> {
                eventRequestTablePanel.refreshTable();
                cardLayout.show(formPanel, "TABLE");
            });
        }

        exitButton.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Log Out", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new MainMenu1().setVisible(true);
            }
        });

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 10, 10, 10);
        buttonPanel.add(calendarButton, gbc);

        gbc.gridy++;
        buttonPanel.add(eventButton, gbc);

        if (logsButton != null) {
            gbc.gridy++;
            buttonPanel.add(logsButton, gbc);
        }

        gbc.gridy++;
        buttonPanel.add(exitButton, gbc);

        return buttonPanel;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        button.setBackground(RTU_NAVY);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(RTU_NAVY_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(RTU_NAVY);
            }
        });
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu2("Student").setVisible(true));
    }
}