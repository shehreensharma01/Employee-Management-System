package ui;

import dao.EmployeeDAO;
import dao.SalaryDAO;
import model.Employee;
import model.Salary;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SalaryPanel extends JPanel {
    private DashboardFrame parent;
    private SalaryDAO salaryDAO = new SalaryDAO();
    private EmployeeDAO employeeDAO = new EmployeeDAO();
    private JTable table;
    private DefaultTableModel tableModel;

    public SalaryPanel(DashboardFrame parent) {
        this.parent = parent;
        setLayout(new BorderLayout());
        setBackground(DashboardFrame.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        refreshTable();
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        JLabel title = new JLabel("Salary Management");
        title.setFont(DashboardFrame.HEADER_FONT);
        title.setForeground(DashboardFrame.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);

        JButton addBtn = DashboardFrame.createStyledButton("+ Process Salary", DashboardFrame.SUCCESS);
        addBtn.setPreferredSize(new Dimension(145, 35));
        addBtn.addActionListener(e -> showProcessSalaryDialog());
        actionPanel.add(addBtn);

        JButton payslipBtn = DashboardFrame.createStyledButton("View Payslip", new Color(142, 68, 173));
        payslipBtn.addActionListener(e -> showPayslipDialog());
        actionPanel.add(payslipBtn);

        JButton refreshBtn = DashboardFrame.createStyledButton("Refresh", new Color(52, 73, 94));
        refreshBtn.addActionListener(e -> refreshTable());
        actionPanel.add(refreshBtn);

        header.add(actionPanel, BorderLayout.EAST);
        return header;
    }

    private JScrollPane createTablePanel() {
        String[] columns = {"ID", "Emp Code", "Employee", "Pay Month", "Basic", "HRA", "DA",
                "Medical", "Travel", "PF Ded.", "Tax Ded.", "Other Ded.", "Net Salary", "Status", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return col == 14; }
        };

        table = new JTable(tableModel);
        table.setFont(DashboardFrame.TABLE_FONT);
        table.setRowHeight(38);
        table.setSelectionBackground(new Color(214, 234, 248));
        table.setSelectionForeground(DashboardFrame.TEXT_PRIMARY);
        table.setGridColor(new Color(230, 230, 230));
        table.setShowVerticalLines(false);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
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

        // Status column color
        table.getColumnModel().getColumn(13).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(CENTER);
                if ("Paid".equals(value)) setForeground(DashboardFrame.SUCCESS);
                else setForeground(DashboardFrame.WARNING);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                if (isSelected) setBackground(table.getSelectionBackground());
                else setBackground(Color.WHITE);
                return this;
            }
        });

        table.getColumnModel().getColumn(0).setPreferredWidth(35);
        table.getColumnModel().getColumn(1).setPreferredWidth(75);
        table.getColumnModel().getColumn(2).setPreferredWidth(130);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        for (int i = 4; i <= 11; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(80);
        table.getColumnModel().getColumn(12).setPreferredWidth(100);
        table.getColumnModel().getColumn(13).setPreferredWidth(70);
        table.getColumnModel().getColumn(14).setPreferredWidth(130);

        table.getColumnModel().getColumn(14).setCellRenderer(new SalaryButtonRenderer());
        table.getColumnModel().getColumn(14).setCellEditor(new SalaryButtonEditor(this));

        JScrollPane scrollPane = new JScrollPane(table,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    void refreshTable() {
        List<Salary> salaries = salaryDAO.getAllSalaries();
        tableModel.setRowCount(0);
        for (Salary s : salaries) {
            tableModel.addRow(new Object[]{
                    s.getId(), s.getEmpCode(), s.getEmployeeName(), s.getPayMonth(),
                    String.format("%.0f", s.getBasicSalary()),
                    String.format("%.0f", s.getHra()),
                    String.format("%.0f", s.getDa()),
                    String.format("%.0f", s.getMedicalAllowance()),
                    String.format("%.0f", s.getTravelAllowance()),
                    String.format("%.0f", s.getPfDeduction()),
                    String.format("%.0f", s.getTaxDeduction()),
                    String.format("%.0f", s.getOtherDeductions()),
                    String.format("%.2f", s.getNetSalary()),
                    s.getStatus(),
                    s.getStatus()
            });
        }
    }

    void markAsPaid(int row) {
        int salaryId = (int) tableModel.getValueAt(row, 0);
        String status = (String) tableModel.getValueAt(row, 13);
        if ("Paid".equals(status)) {
            JOptionPane.showMessageDialog(parent, "This salary is already marked as paid.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(parent,
                "Mark this salary as paid?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (salaryDAO.updateSalaryStatus(salaryId, "Paid")) {
                JOptionPane.showMessageDialog(parent, "Salary marked as paid.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            }
        }
    }

    void deleteSalaryRecord(int row) {
        int salaryId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(parent,
                "Delete this salary record?", "Confirm Delete",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (salaryDAO.deleteSalary(salaryId)) {
                JOptionPane.showMessageDialog(parent, "Salary record deleted.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            }
        }
    }

    private void showProcessSalaryDialog() {
        JDialog dialog = new JDialog(parent, "Process Salary", true);
        dialog.setSize(520, 580);
        dialog.setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5);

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

        // Pay month
        JLabel monthLabel = new JLabel("Pay Month (YYYY-MM):");
        monthLabel.setFont(DashboardFrame.LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(monthLabel, gbc);

        JTextField monthField = new JTextField(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM")));
        monthField.setFont(DashboardFrame.FIELD_FONT);
        gbc.gridx = 1;
        panel.add(monthField, gbc);

        JTextField basicField = addSalaryField(panel, gbc, "Basic Salary:", 2);
        JTextField hraField = addSalaryField(panel, gbc, "HRA:", 3);
        JTextField daField = addSalaryField(panel, gbc, "DA:", 4);
        JTextField medicalField = addSalaryField(panel, gbc, "Medical Allowance:", 5);
        JTextField travelField = addSalaryField(panel, gbc, "Travel Allowance:", 6);
        JTextField pfField = addSalaryField(panel, gbc, "PF Deduction:", 7);
        JTextField taxField = addSalaryField(panel, gbc, "Tax Deduction:", 8);
        JTextField otherField = addSalaryField(panel, gbc, "Other Deductions:", 9);

        // Net salary display
        JLabel netLabel = new JLabel("Net Salary:");
        netLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        gbc.gridx = 0; gbc.gridy = 10;
        panel.add(netLabel, gbc);

        JLabel netValue = new JLabel("0.00");
        netValue.setFont(new Font("Segoe UI", Font.BOLD, 16));
        netValue.setForeground(DashboardFrame.SUCCESS);
        gbc.gridx = 1;
        panel.add(netValue, gbc);

        // Auto-calculate net salary
        Runnable calcNet = () -> {
            try {
                double basic = parseDouble(basicField.getText());
                double hra = parseDouble(hraField.getText());
                double da = parseDouble(daField.getText());
                double medical = parseDouble(medicalField.getText());
                double travel = parseDouble(travelField.getText());
                double pf = parseDouble(pfField.getText());
                double tax = parseDouble(taxField.getText());
                double other = parseDouble(otherField.getText());
                double net = basic + hra + da + medical + travel - pf - tax - other;
                netValue.setText(String.format("%.2f", net));
                netValue.setForeground(net >= 0 ? DashboardFrame.SUCCESS : DashboardFrame.DANGER);
            } catch (Exception ignored) {}
        };

        JTextField[] fields = {basicField, hraField, daField, medicalField, travelField, pfField, taxField, otherField};
        for (JTextField f : fields) {
            f.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                public void insertUpdate(javax.swing.event.DocumentEvent e) { calcNet.run(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { calcNet.run(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { calcNet.run(); }
            });
        }

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        JButton saveBtn = DashboardFrame.createStyledButton("Process", DashboardFrame.SUCCESS);
        JButton cancelBtn = DashboardFrame.createStyledButton("Cancel", DashboardFrame.DANGER);

        saveBtn.addActionListener(e -> {
            try {
                if (empCombo.getSelectedIndex() < 0 || monthField.getText().trim().isEmpty()
                        || basicField.getText().trim().isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Employee, Pay Month, and Basic Salary are required.",
                            "Validation Error", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Employee selectedEmp = employees.get(empCombo.getSelectedIndex());
                Salary salary = new Salary();
                salary.setEmployeeId(selectedEmp.getId());
                salary.setPayMonth(monthField.getText().trim());
                salary.setBasicSalary(parseDouble(basicField.getText()));
                salary.setHra(parseDouble(hraField.getText()));
                salary.setDa(parseDouble(daField.getText()));
                salary.setMedicalAllowance(parseDouble(medicalField.getText()));
                salary.setTravelAllowance(parseDouble(travelField.getText()));
                salary.setPfDeduction(parseDouble(pfField.getText()));
                salary.setTaxDeduction(parseDouble(taxField.getText()));
                salary.setOtherDeductions(parseDouble(otherField.getText()));
                salary.setPayDate(Date.valueOf(LocalDate.now()));
                salary.setStatus("Pending");

                if (salaryDAO.addSalary(salary)) {
                    JOptionPane.showMessageDialog(dialog, "Salary processed successfully!",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshTable();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to process salary.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter valid numeric values.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        gbc.gridx = 0; gbc.gridy = 11; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);
        panel.add(buttonPanel, gbc);

        dialog.add(new JScrollPane(panel));
        dialog.setVisible(true);
    }

    private void showPayslipDialog() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(parent, "Please select a salary record from the table first.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int salaryId = (int) tableModel.getValueAt(selectedRow, 0);
        String empCode = (String) tableModel.getValueAt(selectedRow, 1);
        String empName = (String) tableModel.getValueAt(selectedRow, 2);
        String payMonth = (String) tableModel.getValueAt(selectedRow, 3);

        JDialog dialog = new JDialog(parent, "Payslip - " + empName, true);
        dialog.setSize(500, 550);
        dialog.setLocationRelativeTo(parent);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Company header
        JPanel companyPanel = new JPanel();
        companyPanel.setBackground(DashboardFrame.PRIMARY);
        companyPanel.setPreferredSize(new Dimension(0, 70));
        companyPanel.setLayout(new GridBagLayout());
        JLabel companyLabel = new JLabel("EMPLOYEE MANAGEMENT SYSTEM");
        companyLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        companyLabel.setForeground(Color.WHITE);
        companyPanel.add(companyLabel);
        panel.add(companyPanel, BorderLayout.NORTH);

        // Payslip details
        JPanel detailPanel = new JPanel(new GridBagLayout());
        detailPanel.setBackground(Color.WHITE);
        detailPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 5, 4, 5);
        gbc.weightx = 0.5;

        int row = 0;
        addPayslipRow(detailPanel, gbc, row++, "Employee Code:", empCode);
        addPayslipRow(detailPanel, gbc, row++, "Employee Name:", empName);
        addPayslipRow(detailPanel, gbc, row++, "Pay Month:", payMonth);

        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(200, 200, 200));
        detailPanel.add(sep, gbc);
        gbc.gridwidth = 1;

        addPayslipRow(detailPanel, gbc, row++, "Basic Salary:", (String) tableModel.getValueAt(selectedRow, 4));
        addPayslipRow(detailPanel, gbc, row++, "HRA:", (String) tableModel.getValueAt(selectedRow, 5));
        addPayslipRow(detailPanel, gbc, row++, "DA:", (String) tableModel.getValueAt(selectedRow, 6));
        addPayslipRow(detailPanel, gbc, row++, "Medical Allowance:", (String) tableModel.getValueAt(selectedRow, 7));
        addPayslipRow(detailPanel, gbc, row++, "Travel Allowance:", (String) tableModel.getValueAt(selectedRow, 8));

        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        JSeparator sep2 = new JSeparator();
        sep2.setForeground(new Color(200, 200, 200));
        detailPanel.add(sep2, gbc);
        gbc.gridwidth = 1;

        addPayslipRow(detailPanel, gbc, row++, "PF Deduction:", (String) tableModel.getValueAt(selectedRow, 9));
        addPayslipRow(detailPanel, gbc, row++, "Tax Deduction:", (String) tableModel.getValueAt(selectedRow, 10));
        addPayslipRow(detailPanel, gbc, row++, "Other Deductions:", (String) tableModel.getValueAt(selectedRow, 11));

        gbc.gridx = 0; gbc.gridy = row++; gbc.gridwidth = 2;
        JSeparator sep3 = new JSeparator();
        sep3.setForeground(DashboardFrame.PRIMARY);
        detailPanel.add(sep3, gbc);
        gbc.gridwidth = 1;

        JLabel netLbl = new JLabel("NET SALARY:");
        netLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        netLbl.setForeground(DashboardFrame.TEXT_PRIMARY);
        gbc.gridx = 0; gbc.gridy = row;
        detailPanel.add(netLbl, gbc);

        JLabel netVal = new JLabel((String) tableModel.getValueAt(selectedRow, 12));
        netVal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        netVal.setForeground(DashboardFrame.SUCCESS);
        gbc.gridx = 1;
        detailPanel.add(netVal, gbc);

        panel.add(detailPanel, BorderLayout.CENTER);

        JButton closeBtn = DashboardFrame.createStyledButton("Close", DashboardFrame.PRIMARY);
        closeBtn.addActionListener(e -> dialog.dispose());
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnPanel.setOpaque(false);
        btnPanel.add(closeBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void addPayslipRow(JPanel panel, GridBagConstraints gbc, int row, String label, String value) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(DashboardFrame.TEXT_SECONDARY);
        gbc.gridx = 0; gbc.gridy = row;
        panel.add(lbl, gbc);

        JLabel val = new JLabel(value != null ? value : "");
        val.setFont(new Font("Segoe UI", Font.BOLD, 13));
        val.setForeground(DashboardFrame.TEXT_PRIMARY);
        gbc.gridx = 1;
        panel.add(val, gbc);
    }

    private JTextField addSalaryField(JPanel panel, GridBagConstraints gbc, String label, int row) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(DashboardFrame.LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1;
        panel.add(lbl, gbc);

        JTextField field = new JTextField("0");
        field.setFont(DashboardFrame.FIELD_FONT);
        field.setPreferredSize(new Dimension(200, 28));
        gbc.gridx = 1;
        panel.add(field, gbc);
        return field;
    }

    private double parseDouble(String s) {
        if (s == null || s.trim().isEmpty()) return 0;
        return Double.parseDouble(s.trim());
    }

    // Button renderer/editor for salary table
    static class SalaryButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private final JButton paidBtn = new JButton("Mark Paid");
        private final JButton deleteBtn = new JButton("Delete");

        public SalaryButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 3, 2));
            styleSmallButton(paidBtn, DashboardFrame.SUCCESS);
            styleSmallButton(deleteBtn, DashboardFrame.DANGER);
            add(paidBtn);
            add(deleteBtn);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            String status = value != null ? value.toString() : "";
            paidBtn.setEnabled(!"Paid".equals(status));
            return this;
        }
    }

    static class SalaryButtonEditor extends DefaultCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 3, 2));
        private final JButton paidBtn = new JButton("Mark Paid");
        private final JButton deleteBtn = new JButton("Delete");
        private int currentRow;
        private SalaryPanel salaryPanel;

        public SalaryButtonEditor(SalaryPanel salaryPanel) {
            super(new JCheckBox());
            this.salaryPanel = salaryPanel;

            styleSmallButton(paidBtn, DashboardFrame.SUCCESS);
            paidBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            styleSmallButton(deleteBtn, DashboardFrame.DANGER);
            deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            panel.add(paidBtn);
            panel.add(deleteBtn);

            paidBtn.addActionListener(e -> {
                fireEditingStopped();
                salaryPanel.markAsPaid(currentRow);
            });
            deleteBtn.addActionListener(e -> {
                fireEditingStopped();
                salaryPanel.deleteSalaryRecord(currentRow);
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
        btn.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
    }
}
