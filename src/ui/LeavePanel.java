package ui;

import dao.EmployeeDAO;
import dao.LeaveDAO;
import model.Employee;
import model.LeaveRequest;
import model.LeaveType;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class LeavePanel extends JPanel {
    private DashboardFrame parent;
    private LeaveDAO leaveDAO = new LeaveDAO();
    private EmployeeDAO employeeDAO = new EmployeeDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterCombo;

    public LeavePanel(DashboardFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(DashboardFrame.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        refreshTable("All");
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel title = new JLabel("Leave Management");
        title.setFont(DashboardFrame.HEADER_FONT);
        title.setForeground(DashboardFrame.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);

        JLabel filterLabel = new JLabel("Filter: ");
        filterLabel.setFont(DashboardFrame.LABEL_FONT);
        actionPanel.add(filterLabel);

        filterCombo = new JComboBox<>(new String[]{"All", "Pending", "Approved", "Rejected"});
        filterCombo.setFont(DashboardFrame.FIELD_FONT);
        filterCombo.setPreferredSize(new Dimension(130, 35));
        filterCombo.addActionListener(e -> refreshTable((String) filterCombo.getSelectedItem()));
        actionPanel.add(filterCombo);

        JButton applyBtn = DashboardFrame.createStyledButton("+ Apply Leave", DashboardFrame.SUCCESS);
        applyBtn.addActionListener(e -> showApplyLeaveDialog());
        actionPanel.add(applyBtn);

        JButton balanceBtn = DashboardFrame.createStyledButton("Leave Balance", new Color(142, 68, 173));
        balanceBtn.addActionListener(e -> showLeaveBalanceDialog());
        actionPanel.add(balanceBtn);

        JButton refreshBtn = DashboardFrame.createStyledButton("Refresh", new Color(52, 73, 94));
        refreshBtn.addActionListener(e -> {
            filterCombo.setSelectedIndex(0);
            refreshTable("All");
        });
        actionPanel.add(refreshBtn);

        header.add(actionPanel, BorderLayout.EAST);
        return header;
    }

    private JScrollPane createTablePanel() {
        String[] columns = {"ID", "Emp Code", "Employee", "Leave Type", "From", "To",
                "Days", "Reason", "Status", "Applied On", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return col == 10; }
        };

        table = new JTable(tableModel);
        table.setFont(DashboardFrame.TABLE_FONT);
        table.setRowHeight(38);
        table.setSelectionBackground(new Color(214, 234, 248));
        table.setSelectionForeground(DashboardFrame.TEXT_PRIMARY);
        table.setGridColor(new Color(230, 230, 230));
        table.setShowVerticalLines(false);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(DashboardFrame.TABLE_HEADER_FONT);
        header.setBackground(DashboardFrame.PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 40));
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < table.getColumnCount() - 1; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        // Status column with color
        table.getColumnModel().getColumn(8).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTER);
                if ("Approved".equals(value)) setForeground(DashboardFrame.SUCCESS);
                else if ("Rejected".equals(value)) setForeground(DashboardFrame.DANGER);
                else if ("Pending".equals(value)) setForeground(DashboardFrame.WARNING);
                else setForeground(DashboardFrame.TEXT_PRIMARY);
                if (isSelected) setBackground(table.getSelectionBackground());
                else setBackground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                return this;
            }
        });

        table.getColumnModel().getColumn(0).setPreferredWidth(35);
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        table.getColumnModel().getColumn(1).setPreferredWidth(75);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(90);
        table.getColumnModel().getColumn(6).setPreferredWidth(45);
        table.getColumnModel().getColumn(7).setPreferredWidth(140);
        table.getColumnModel().getColumn(8).setPreferredWidth(75);
        table.getColumnModel().getColumn(9).setPreferredWidth(100);
        table.getColumnModel().getColumn(10).setPreferredWidth(160);

        table.getColumnModel().getColumn(10).setCellRenderer(new LeaveButtonRenderer());
        table.getColumnModel().getColumn(10).setCellEditor(new LeaveButtonEditor(this));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    void refreshTable(String filter) {
        List<LeaveRequest> leaves;
        if ("Pending".equals(filter)) {
            leaves = leaveDAO.getPendingLeaves();
        } else {
            leaves = leaveDAO.getAllLeaveRequests();
            if (!"All".equals(filter)) {
                leaves.removeIf(l -> !l.getStatus().equals(filter));
            }
        }
        loadTableData(leaves);
    }

    private void loadTableData(List<LeaveRequest> leaves) {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (LeaveRequest lr : leaves) {
            tableModel.addRow(new Object[]{
                    lr.getId(),
                    lr.getEmpCode(),
                    lr.getEmployeeName(),
                    lr.getLeaveTypeName(),
                    sdf.format(lr.getStartDate()),
                    sdf.format(lr.getEndDate()),
                    lr.getTotalDays(),
                    lr.getReason(),
                    lr.getStatus(),
                    lr.getAppliedOn() != null ? sdf.format(lr.getAppliedOn()) : "",
                    lr.getStatus()
            });
        }
    }

    void approveLeave(int row) {
        int leaveId = (int) tableModel.getValueAt(row, 0);
        String status = (String) tableModel.getValueAt(row, 8);
        if (!"Pending".equals(status)) {
            JOptionPane.showMessageDialog(parent, "This leave has already been " + status.toLowerCase() + ".",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (leaveDAO.updateLeaveStatus(leaveId, "Approved", parent.getAdminId())) {
            JOptionPane.showMessageDialog(parent, "Leave approved.", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshTable((String) filterCombo.getSelectedItem());
        }
    }

    void rejectLeave(int row) {
        int leaveId = (int) tableModel.getValueAt(row, 0);
        String status = (String) tableModel.getValueAt(row, 8);
        if (!"Pending".equals(status)) {
            JOptionPane.showMessageDialog(parent, "This leave has already been " + status.toLowerCase() + ".",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (leaveDAO.updateLeaveStatus(leaveId, "Rejected", parent.getAdminId())) {
            JOptionPane.showMessageDialog(parent, "Leave rejected.", "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshTable((String) filterCombo.getSelectedItem());
        }
    }

    private void showApplyLeaveDialog() {
        JDialog dialog = new JDialog(parent, "Apply for Leave", true);
        dialog.setSize(480, 450);
        dialog.setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        // Employee selector
        JLabel empLabel = new JLabel("Employee:");
        empLabel.setFont(DashboardFrame.LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(empLabel, gbc);

        List<Employee> employees = employeeDAO.getAllEmployees();
        JComboBox<String> empCombo = new JComboBox<>();
        for (Employee emp : employees) {
            empCombo.addItem(emp.getEmpCode() + " - " + emp.getFullName());
        }
        empCombo.setFont(DashboardFrame.FIELD_FONT);
        gbc.gridx = 1;
        panel.add(empCombo, gbc);

        // Leave type
        JLabel typeLabel = new JLabel("Leave Type:");
        typeLabel.setFont(DashboardFrame.LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(typeLabel, gbc);

        List<LeaveType> leaveTypes = leaveDAO.getAllLeaveTypes();
        JComboBox<LeaveType> typeCombo = new JComboBox<>(leaveTypes.toArray(new LeaveType[0]));
        typeCombo.setFont(DashboardFrame.FIELD_FONT);
        gbc.gridx = 1;
        panel.add(typeCombo, gbc);

        // Start date
        JLabel startLabel = new JLabel("Start Date (YYYY-MM-DD):");
        startLabel.setFont(DashboardFrame.LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(startLabel, gbc);

        JTextField startField = new JTextField();
        startField.setFont(DashboardFrame.FIELD_FONT);
        gbc.gridx = 1;
        panel.add(startField, gbc);

        // End date
        JLabel endLabel = new JLabel("End Date (YYYY-MM-DD):");
        endLabel.setFont(DashboardFrame.LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(endLabel, gbc);

        JTextField endField = new JTextField();
        endField.setFont(DashboardFrame.FIELD_FONT);
        gbc.gridx = 1;
        panel.add(endField, gbc);

        // Reason
        JLabel reasonLabel = new JLabel("Reason:");
        reasonLabel.setFont(DashboardFrame.LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(reasonLabel, gbc);

        JTextArea reasonArea = new JTextArea(3, 20);
        reasonArea.setFont(DashboardFrame.FIELD_FONT);
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        JScrollPane reasonScroll = new JScrollPane(reasonArea);
        gbc.gridx = 1;
        panel.add(reasonScroll, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        JButton saveBtn = DashboardFrame.createStyledButton("Submit", DashboardFrame.SUCCESS);
        JButton cancelBtn = DashboardFrame.createStyledButton("Cancel", DashboardFrame.DANGER);

        saveBtn.addActionListener(e -> {
            try {
                if (empCombo.getSelectedIndex() < 0 || startField.getText().trim().isEmpty()
                        || endField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "All fields are required.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Employee selectedEmp = employees.get(empCombo.getSelectedIndex());
                LeaveType selectedType = (LeaveType) typeCombo.getSelectedItem();
                LocalDate start = LocalDate.parse(startField.getText().trim());
                LocalDate end = LocalDate.parse(endField.getText().trim());

                if (end.isBefore(start)) {
                    JOptionPane.showMessageDialog(dialog, "End date cannot be before start date.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                int totalDays = (int) ChronoUnit.DAYS.between(start, end) + 1;

                LeaveRequest lr = new LeaveRequest();
                lr.setEmployeeId(selectedEmp.getId());
                lr.setLeaveTypeId(selectedType.getId());
                lr.setStartDate(Date.valueOf(start));
                lr.setEndDate(Date.valueOf(end));
                lr.setTotalDays(totalDays);
                lr.setReason(reasonArea.getText().trim());

                if (leaveDAO.addLeaveRequest(lr)) {
                    JOptionPane.showMessageDialog(dialog, "Leave request submitted for " + totalDays + " day(s).",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshTable((String) filterCombo.getSelectedItem());
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to submit leave request.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid date format. Use YYYY-MM-DD.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);
        panel.add(buttonPanel, gbc);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showLeaveBalanceDialog() {
        JDialog dialog = new JDialog(parent, "Leave Balance Report", true);
        dialog.setSize(650, 500);
        dialog.setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        topPanel.setOpaque(false);

        JLabel empLabel = new JLabel("Select Employee:");
        empLabel.setFont(DashboardFrame.LABEL_FONT);
        topPanel.add(empLabel);

        List<Employee> employees = employeeDAO.getAllEmployees();
        JComboBox<String> empCombo = new JComboBox<>();
        for (Employee emp : employees) {
            empCombo.addItem(emp.getEmpCode() + " - " + emp.getFullName());
        }
        empCombo.setFont(DashboardFrame.FIELD_FONT);
        topPanel.add(empCombo);

        JButton showBtn = DashboardFrame.createStyledButton("Show Balance", DashboardFrame.PRIMARY);
        topPanel.add(showBtn);

        panel.add(topPanel, BorderLayout.NORTH);

        String[] cols = {"Leave Type", "Max Days/Year", "Taken", "Remaining"};
        DefaultTableModel balanceModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable balanceTable = new JTable(balanceModel);
        balanceTable.setFont(DashboardFrame.TABLE_FONT);
        balanceTable.setRowHeight(35);

        JTableHeader bHeader = balanceTable.getTableHeader();
        bHeader.setFont(DashboardFrame.TABLE_HEADER_FONT);
        bHeader.setBackground(DashboardFrame.PRIMARY);
        bHeader.setForeground(Color.WHITE);
        bHeader.setPreferredSize(new Dimension(0, 38));

        DefaultTableCellRenderer cr = new DefaultTableCellRenderer();
        cr.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i = 0; i < 4; i++) balanceTable.getColumnModel().getColumn(i).setCellRenderer(cr);

        JScrollPane sp = new JScrollPane(balanceTable);
        sp.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        panel.add(sp, BorderLayout.CENTER);

        showBtn.addActionListener(e -> {
            if (empCombo.getSelectedIndex() < 0) return;
            Employee emp = employees.get(empCombo.getSelectedIndex());
            List<LeaveType> types = leaveDAO.getAllLeaveTypes();
            int year = LocalDate.now().getYear();
            balanceModel.setRowCount(0);
            for (LeaveType lt : types) {
                int taken = leaveDAO.getLeavesTakenByType(emp.getId(), lt.getId(), year);
                int remaining = Math.max(0, lt.getMaxDaysPerYear() - taken);
                balanceModel.addRow(new Object[]{
                        lt.getName(), lt.getMaxDaysPerYear(), taken, remaining
                });
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }

    // Button renderer for approve/reject actions
    static class LeaveButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private final JButton approveBtn = new JButton("Approve");
        private final JButton rejectBtn = new JButton("Reject");

        public LeaveButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 2));
            styleSmallButton(approveBtn, DashboardFrame.SUCCESS);
            styleSmallButton(rejectBtn, DashboardFrame.DANGER);
            add(approveBtn);
            add(rejectBtn);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            String status = value != null ? value.toString() : "";
            boolean isPending = "Pending".equals(status);
            approveBtn.setEnabled(isPending);
            rejectBtn.setEnabled(isPending);
            return this;
        }
    }

    static class LeaveButtonEditor extends DefaultCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 2));
        private final JButton approveBtn = new JButton("Approve");
        private final JButton rejectBtn = new JButton("Reject");
        private int currentRow;
        private LeavePanel leavePanel;

        public LeaveButtonEditor(LeavePanel leavePanel) {
            super(new JCheckBox());
            this.leavePanel = leavePanel;

            styleSmallButton(approveBtn, DashboardFrame.SUCCESS);
            approveBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            styleSmallButton(rejectBtn, DashboardFrame.DANGER);
            rejectBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            panel.add(approveBtn);
            panel.add(rejectBtn);

            approveBtn.addActionListener(e -> {
                fireEditingStopped();
                leavePanel.approveLeave(currentRow);
            });
            rejectBtn.addActionListener(e -> {
                fireEditingStopped();
                leavePanel.rejectLeave(currentRow);
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            currentRow = row;
            panel.setBackground(table.getSelectionBackground());
            return panel;
        }

        @Override
        public Object getCellEditorValue() { return ""; }
    }

    private static void styleSmallButton(JButton btn, Color bgColor) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
    }
}
