import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class EventRequestTablePanel extends JPanel {
    private static final String REQUESTS_FILE = "requests.txt";
    private static final Color RTU_NAVY = new Color(22, 47, 101);
    private static final Color RTU_GOLD = new Color(232, 175, 48);
    private static final Color RTU_CREAM = new Color(242, 236, 215);
    private static final Color APPROVED_GREEN = new Color(46, 125, 50);

    private DefaultTableModel model;
    private JTable table;
    private String userType;
    private JPanel mainPanel;
    private CalendarPanel calendarPanel;

    public EventRequestTablePanel(String userType, CalendarPanel calendarPanel) {
        this.userType = userType;
        this.calendarPanel = calendarPanel;
        setBackground(RTU_CREAM);
        setOpaque(true);
        setLayout(new BorderLayout());

        mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(RTU_CREAM);
        refreshTable();
        add(mainPanel, BorderLayout.CENTER);
    }

    private void showNoRequestMessage() {
        mainPanel.removeAll();
        JLabel noRequestLabel = new JLabel("No request submitted.", SwingConstants.CENTER);
        noRequestLabel.setFont(new Font("Bahnschrift", Font.PLAIN, 24));
        noRequestLabel.setForeground(RTU_NAVY);
        mainPanel.add(noRequestLabel, BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void showTable(List<String[]> data) {
        mainPanel.removeAll();

        String[] columnNames = {"Date", "Info", "Venue", "Remarks", "Action"};
        model = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return userType.equals("Admin") && (column == 3 || column == 4);
            }

            @Override
            public void setValueAt(Object aValue, int row, int column) {
                super.setValueAt(aValue, row, column);
                if (column == 3 && userType.equals("Admin")) {
                    updateRemarksInFile(row, aValue.toString());
                }
            }
        };

        for (String[] row : data) {
            model.addRow(row);
        }

        table = new JTable(model);
        table.setFont(new Font("Bahnschrift", Font.PLAIN, 15));
        table.setRowHeight(40);
        table.setBackground(RTU_CREAM);
        table.setForeground(RTU_NAVY);
        table.getTableHeader().setFont(new Font("Bahnschrift", Font.BOLD, 16));
        table.getTableHeader().setBackground(RTU_NAVY);
        table.getTableHeader().setForeground(Color.WHITE);

        table.setDefaultRenderer(Object.class, new MultiLineTableCellRenderer());
        table.getColumnModel().getColumn(0).setPreferredWidth(200);
        table.getColumnModel().getColumn(1).setPreferredWidth(400);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        JComboBox<String> remarksComboBox = new JComboBox<>(new String[]{"Pending", "Approved", "Declined"});
        table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(remarksComboBox));
        table.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, col);
                setHorizontalAlignment(SwingConstants.CENTER);
                if ("Approved".equals(value)) {
                    c.setForeground(APPROVED_GREEN);
                } else if ("Declined".equals(value)) {
                    c.setForeground(Color.RED);
                } else {
                    c.setForeground(new Color(180, 120, 0));
                }
                return c;
            }
        });

        if (userType.equals("Admin")) {
            table.getColumnModel().getColumn(4).setCellRenderer(new ButtonRenderer());
            table.getColumnModel().getColumn(4).setCellEditor(new ButtonEditor(new JCheckBox()));
        } else {
            table.removeColumn(table.getColumnModel().getColumn(4));
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(RTU_GOLD, 2));
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public void refreshTable() {
        List<String[]> data = loadRequestsFromFile();
        if (data.isEmpty()) {
            showNoRequestMessage();
        } else {
            showTable(data);
        }
    }

    private List<String[]> loadRequestsFromFile() {
        List<String[]> data = new ArrayList<>();
        File file = new File(REQUESTS_FILE);
        if (!file.exists()) return data;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] rowData = line.split(",");
                if (rowData.length >= 13) {
                    String remarks = rowData[12].trim();
                    if (!remarks.equals("Approved") && !remarks.equals("Declined")) {
                        remarks = "Pending";
                    }
                    String formattedDate = rowData[8] + "\n" + rowData[9] + " - " + rowData[10];
                    String formattedInfo = userType.equals("Admin")
                            ? "Name: " + rowData[0] + "\nProgram: " + rowData[1] + "\nCollege: " + rowData[2]
                              + "\nStudent ID: " + rowData[3] + "\nEmail: " + rowData[5]
                              + "\nPurpose: " + rowData[11]
                            : "Program: " + rowData[1] + "\nCollege: " + rowData[2] + "\nPurpose: " + rowData[11];
                    String formattedVenue = rowData[7] + " (" + rowData[6] + ")";
                    data.add(new String[]{formattedDate, formattedInfo, formattedVenue, remarks, "Delete"});
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to load requests!", "Error", JOptionPane.ERROR_MESSAGE);
        }
        return data;
    }

    private void updateRemarksInFile(int row, String newRemarks) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                File file = new File(REQUESTS_FILE);
                List<String> lines = readAllLines(file);
                if (row >= 0 && row < lines.size()) {
                    String[] data = lines.get(row).split(",");
                    if (data.length >= 13) {
                        data[12] = newRemarks;
                        lines.set(row, String.join(",", data));
                        writeAllLines(file, lines);
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                model.fireTableCellUpdated(row, 3);
                calendarPanel.forceRefresh();
            }
        }.execute();
    }

    private void deleteRequestFromFile(int row) {
        if (row < 0) return;
        int confirm = JOptionPane.showConfirmDialog(this, "Delete this event request?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                File file = new File(REQUESTS_FILE);
                List<String> lines = readAllLines(file);
                if (row < lines.size()) {
                    lines.remove(row);
                    writeAllLines(file, lines);
                }
                return null;
            }

            @Override
            protected void done() {
                refreshTable();
                calendarPanel.forceRefresh();
            }
        }.execute();
    }

    private List<String> readAllLines(File file) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) lines.add(line);
        } catch (IOException e) {
            SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(this, "Failed to read requests file!", "Error", JOptionPane.ERROR_MESSAGE));
        }
        return lines;
    }

    private void writeAllLines(File file, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            SwingUtilities.invokeLater(() ->
                    JOptionPane.showMessageDialog(this, "Failed to update requests file!", "Error", JOptionPane.ERROR_MESSAGE));
        }
    }

    private class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
            setBackground(RTU_NAVY);
            setForeground(Color.WHITE);
            setFont(new Font("Bahnschrift", Font.BOLD, 14));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            setText("Delete");
            return this;
        }
    }

    private class ButtonEditor extends DefaultCellEditor {
        private final JButton button;
        private int currentRow = -1;
        private boolean isPushed;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton("Delete");
            button.setOpaque(true);
            button.setBackground(RTU_NAVY);
            button.setForeground(Color.WHITE);
            button.setFont(new Font("Bahnschrift", Font.BOLD, 14));
            button.addActionListener(e -> fireEditingStopped());
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object value, boolean isSelected, int row, int col) {
            currentRow = row;
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            if (isPushed && currentRow >= 0) {
                deleteRequestFromFile(currentRow);
            }
            isPushed = false;
            return "Delete";
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }
    }

    private static class MultiLineTableCellRenderer extends JTextArea implements TableCellRenderer {
        public MultiLineTableCellRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            setText(value != null ? value.toString() : "");
            setFont(table.getFont());
            setForeground(isSelected ? Color.WHITE : table.getForeground());
            setBackground(isSelected ? RTU_NAVY : table.getBackground());

            int lineHeight = getFontMetrics(getFont()).getHeight();
            int lines = getText().split("\n").length;
            int preferredHeight = lineHeight * lines + 14;
            if (table.getRowHeight(row) < preferredHeight) {
                table.setRowHeight(row, preferredHeight);
            }
            return this;
        }
    }
}