import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;

public class MainMenu1 extends JFrame {
    private static final Color RTU_NAVY = new Color(22, 47, 101);
    private static final Color RTU_GOLD = new Color(232, 175, 48);
    private static final Color RTU_GOLD_TEXT = new Color(255, 204, 0);
    private static final Color RTU_GOLD_HOVER = new Color(245, 195, 70);
    private static final Color ACTIVE_GREEN = new Color(46, 125, 50);

    private Image backgroundImage;
    private Map<String, String> adminUsers;
    private Map<String, String> studentUsers;
    private static final String ADMIN_USER_FILE = "admin_users.txt";
    private static final String STUDENT_USER_FILE = "student_users.txt";
    private String userType = "";

    private JButton adminButton;
    private JButton studentButton;

    public MainMenu1() {
        setTitle("RTU School Event Scheduling System - Login");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        ImageIcon backgroundIcon = new ImageIcon("IMG/Background.jpg");
        if (backgroundIcon.getImageLoadStatus() == MediaTracker.COMPLETE) {
            backgroundImage = backgroundIcon.getImage();
        } else {
            System.err.println("Warning: Background image not found at IMG/Background.jpg");
        }

        adminUsers = loadUsers(ADMIN_USER_FILE);
        studentUsers = loadUsers(STUDENT_USER_FILE);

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

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);

        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(22, 47, 101, 230));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 30, 20));
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));

        JLabel mainHeader = new JLabel("Rizal Technological University");
        mainHeader.setFont(new Font("Bahnschrift", Font.BOLD, 24));
        mainHeader.setForeground(Color.WHITE);
        mainHeader.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subHeader = new JLabel("Event Scheduling Management System");
        subHeader.setFont(new Font("Bahnschrift", Font.PLAIN, 16));
        subHeader.setForeground(RTU_GOLD_TEXT);
        subHeader.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(mainHeader);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(subHeader);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Login box frame
        JPanel loginBoxPanel = new JPanel();
        loginBoxPanel.setBackground(new Color(22, 47, 101, 210));
        loginBoxPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RTU_GOLD, 2),
                BorderFactory.createEmptyBorder(30, 30, 25, 30)
        ));
        loginBoxPanel.setPreferredSize(new Dimension(560, 320));
        loginBoxPanel.setLayout(new BoxLayout(loginBoxPanel, BoxLayout.Y_AXIS));

        // Role selection buttons
        JPanel userTypePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        userTypePanel.setOpaque(false);

        adminButton = createStyledButton("Admin");
        studentButton = createStyledButton("Student");
        adminButton.setPreferredSize(new Dimension(140, 40));
        studentButton.setPreferredSize(new Dimension(140, 40));

        userTypePanel.add(adminButton);
        userTypePanel.add(studentButton);
        loginBoxPanel.add(userTypePanel);

        // Username row
        JPanel usernamePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        usernamePanel.setOpaque(false);
        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        usernameLabel.setForeground(Color.WHITE);
        usernameLabel.setPreferredSize(new Dimension(95, 28));

        JTextField usernameField = new JTextField(16);
        usernameField.setFont(new Font("Bahnschrift", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RTU_NAVY, 2),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        usernamePanel.add(usernameLabel);
        usernamePanel.add(usernameField);
        loginBoxPanel.add(usernamePanel);

        // Password row
        JPanel passwordPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        passwordPanel.setOpaque(false);
        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        passwordLabel.setForeground(Color.WHITE);
        passwordLabel.setPreferredSize(new Dimension(95, 28));

        JPasswordField passwordField = new JPasswordField(16);
        passwordField.setFont(new Font("Bahnschrift", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(RTU_NAVY, 2),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)
        ));
        passwordPanel.add(passwordLabel);
        passwordPanel.add(passwordField);
        loginBoxPanel.add(passwordPanel);

        // Login and Sign Up buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 12));
        buttonPanel.setOpaque(false);

        JButton loginButton = createStyledButton("Login");
        JButton signUpButton = createStyledButton("Sign Up");
        Dimension buttonSize = new Dimension(150, 40);
        loginButton.setPreferredSize(buttonSize);
        signUpButton.setPreferredSize(buttonSize);

        buttonPanel.add(loginButton);
        buttonPanel.add(signUpButton);
        loginBoxPanel.add(buttonPanel);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        centerPanel.add(loginBoxPanel);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        backgroundPanel.add(mainPanel);
        add(backgroundPanel);

        // Role selection highlights
        adminButton.addActionListener(e -> selectUserType("Admin"));
        studentButton.addActionListener(e -> selectUserType("Student"));

        // Press Enter in password field to log in
        passwordField.addActionListener(e -> loginButton.doClick());

        // Login action
        loginButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (userType.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a user type (Admin or Student).", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both username and password.", "Notice", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Map<String, String> targetMap = userType.equals("Admin") ? adminUsers : studentUsers;
            if (verifyPassword(targetMap.get(username), password)) {
                JOptionPane.showMessageDialog(this, "Login successful as " + userType + "!");
                dispose();
                new MainMenu2(userType).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
                passwordField.setText("");
            }
        });

        signUpButton.addActionListener(e -> new SignUpWindow(this).setVisible(true));
    }

    private void selectUserType(String type) {
        this.userType = type;
        adminButton.setBackground(type.equals("Admin") ? ACTIVE_GREEN : RTU_GOLD);
        studentButton.setBackground(type.equals("Student") ? ACTIVE_GREEN : RTU_GOLD);
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Bahnschrift", Font.BOLD, 16));
        button.setBackground(RTU_GOLD);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!isSelectedRoleButton(button)) {
                    button.setBackground(RTU_GOLD_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!isSelectedRoleButton(button)) {
                    button.setBackground(RTU_GOLD);
                }
            }
        });
        return button;
    }

    private boolean isSelectedRoleButton(JButton button) {
        return (button == adminButton && "Admin".equals(userType))
                || (button == studentButton && "Student".equals(userType));
    }

    private boolean verifyPassword(String storedValue, String inputPassword) {
        if (storedValue == null) return false;
        String hashedInput = hashPassword(inputPassword);
        // Supports both SHA-256 hashed passwords and legacy plaintext entries
        return storedValue.equals(hashedInput) || storedValue.equals(inputPassword);
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : digest) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }

    private Map<String, String> loadUsers(String filename) {
        Map<String, String> userMap = new HashMap<>();
        File file = new File(filename);
        if (!file.exists()) return userMap;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(":", 2);
                if (parts.length == 2) {
                    userMap.put(parts[0].trim(), parts[1].trim());
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users from " + filename + ": " + e.getMessage());
        }
        return userMap;
    }

    void saveUsers(Map<String, String> userMap, String filename) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (Map.Entry<String, String> entry : userMap.entrySet()) {
                writer.write(entry.getKey() + ":" + entry.getValue());
                writer.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to save users!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainMenu1().setVisible(true));
    }

    class SignUpWindow extends JDialog {
        private JTextField newUsernameField;
        private JPasswordField newPasswordField;

        public SignUpWindow(MainMenu1 mainMenu) {
            super(mainMenu, "Sign Up", true);
            setSize(420, 310);
            setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
            setLocationRelativeTo(mainMenu);

            JPanel signUpPanel = new JPanel();
            signUpPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
            signUpPanel.setBackground(RTU_NAVY);
            signUpPanel.setLayout(new BoxLayout(signUpPanel, BoxLayout.Y_AXIS));

            JPanel newUsernamePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            newUsernamePanel.setOpaque(false);
            JLabel newUsernameLabel = new JLabel("New Username:");
            newUsernameLabel.setFont(new Font("Bahnschrift", Font.BOLD, 15));
            newUsernameLabel.setForeground(Color.WHITE);
            newUsernameLabel.setPreferredSize(new Dimension(120, 26));
            newUsernameField = new JTextField(15);
            newUsernameField.setFont(new Font("Bahnschrift", Font.PLAIN, 14));
            newUsernamePanel.add(newUsernameLabel);
            newUsernamePanel.add(newUsernameField);
            signUpPanel.add(newUsernamePanel);

            JPanel newPasswordPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            newPasswordPanel.setOpaque(false);
            JLabel newPasswordLabel = new JLabel("New Password:");
            newPasswordLabel.setFont(new Font("Bahnschrift", Font.BOLD, 15));
            newPasswordLabel.setForeground(Color.WHITE);
            newPasswordLabel.setPreferredSize(new Dimension(120, 26));
            newPasswordField = new JPasswordField(15);
            newPasswordField.setFont(new Font("Bahnschrift", Font.PLAIN, 14));
            newPasswordPanel.add(newPasswordLabel);
            newPasswordPanel.add(newPasswordField);
            signUpPanel.add(newPasswordPanel);

            JPanel userTypePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
            userTypePanel.setOpaque(false);
            JLabel userTypeLabel = new JLabel("Sign up as:");
            userTypeLabel.setFont(new Font("Bahnschrift", Font.BOLD, 15));
            userTypeLabel.setForeground(Color.WHITE);
            userTypeLabel.setPreferredSize(new Dimension(120, 26));
            JComboBox<String> userTypeComboBox = new JComboBox<>(new String[]{"Admin", "Student"});
            userTypeComboBox.setFont(new Font("Bahnschrift", Font.PLAIN, 14));
            userTypePanel.add(userTypeLabel);
            userTypePanel.add(userTypeComboBox);
            signUpPanel.add(userTypePanel);

            JButton submitButton = createStyledButton("Submit");
            JPanel submitPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 12));
            submitPanel.setOpaque(false);
            submitPanel.add(submitButton);
            signUpPanel.add(submitPanel);

            submitButton.addActionListener(e -> {
                String newUsername = newUsernameField.getText().trim();
                String newPassword = new String(newPasswordField.getPassword());
                String selectedUserType = (String) userTypeComboBox.getSelectedItem();

                if (newUsername.isEmpty() || newPassword.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Username and password cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                if (newUsername.contains(":")) {
                    JOptionPane.showMessageDialog(this, "Username cannot contain ':' character!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Map<String, String> targetMap = "Admin".equals(selectedUserType) ? adminUsers : studentUsers;
                String targetFile = "Admin".equals(selectedUserType) ? ADMIN_USER_FILE : STUDENT_USER_FILE;

                if (targetMap.containsKey(newUsername)) {
                    JOptionPane.showMessageDialog(this, selectedUserType + " username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                targetMap.put(newUsername, hashPassword(newPassword));
                saveUsers(targetMap, targetFile);
                JOptionPane.showMessageDialog(this, "Sign up successful as " + selectedUserType + "!");
                dispose();
            });

            add(signUpPanel);
        }
    }
}