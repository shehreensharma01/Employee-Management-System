package ui;

import dao.DepartmentDAO;
import dao.EmployeeDAO;
import model.Department;
import model.Employee;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Date;
import java.text.SimpleDateFormat;
import java.util.List;

public class EmployeePanel extends JPanel {
    private DashboardFrame parent;
    private EmployeeDAO employeeDAO = new EmployeeDAO();
    private DepartmentDAO departmentDAO = new DepartmentDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private List<Employee> currentEmployees;

    public EmployeePanel(DashboardFrame parent) {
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

        JLabel title = new JLabel("Employee Management");
        title.setFont(DashboardFrame.HEADER_FONT);
        title.setForeground(DashboardFrame.TEXT_PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionPanel.setOpaque(false);

        searchField = new JTextField(18);
        searchField.setFont(DashboardFrame.FIELD_FONT);
        searchField.setPreferredSize(new Dimension(200, 35));
        searchField.putClientProperty("JTextField.placeholderText", "Search employees...");
        actionPanel.add(searchField);

        JButton searchBtn = DashboardFrame.createStyledButton("Search", DashboardFrame.PRIMARY);
        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (keyword.isEmpty()) {
                refreshTable();
            } else {
                currentEmployees = employeeDAO.searchEmployees(keyword);
                loadTableData(currentEmployees);
            }
        });
        actionPanel.add(searchBtn);

        JButton addBtn = DashboardFrame.createStyledButton("+ Add Employee", DashboardFrame.SUCCESS);
        addBtn.addActionListener(e -> showAddEditDialog(null));
        actionPanel.add(addBtn);

        JButton refreshBtn = DashboardFrame.createStyledButton("Refresh", new Color(52, 73, 94));
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });
        actionPanel.add(refreshBtn);

        header.add(actionPanel, BorderLayout.EAST);
        return header;
    }

    private JScrollPane createTablePanel() {
        String[] columns = {"ID", "Emp Code", "Name", "Email", "Phone", "Department",
                "Designation", "Joining Date", "Status", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return col == 9; }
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

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(80);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(3).setPreferredWidth(170);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);
        table.getColumnModel().getColumn(5).setPreferredWidth(110);
        table.getColumnModel().getColumn(6).setPreferredWidth(110);
        table.getColumnModel().getColumn(7).setPreferredWidth(100);
        table.getColumnModel().getColumn(8).setPreferredWidth(70);
        table.getColumnModel().getColumn(9).setPreferredWidth(160);

        table.getColumnModel().getColumn(9).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(9).setCellEditor(new ButtonEditor(this));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        scrollPane.getViewport().setBackground(Color.WHITE);
        return scrollPane;
    }

    void refreshTable() {
        currentEmployees = employeeDAO.getAllEmployees();
        loadTableData(currentEmployees);
    }

    private void loadTableData(List<Employee> employees) {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        for (Employee emp : employees) {
            tableModel.addRow(new Object[]{
                    emp.getId(),
                    emp.getEmpCode(),
                    emp.getFullName(),
                    emp.getEmail(),
                    emp.getPhone(),
                    emp.getDepartmentName(),
                    emp.getDesignation(),
                    emp.getDateOfJoining() != null ? sdf.format(emp.getDateOfJoining()) : "",
                    emp.getStatus(),
                    "Edit / Delete"
            });
        }
    }

    void showAddEditDialog(Employee existingEmp) {
        boolean isEdit = existingEmp != null;
        JDialog dialog = new JDialog(parent, isEdit ? "Edit Employee" : "Add New Employee", true);
        dialog.setSize(520, 620);
        dialog.setLocationRelativeTo(parent);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JTextField empCodeField = addFormField(panel, gbc, "Employee Code:", 0);
        JTextField firstNameField = addFormField(panel, gbc, "First Name:", 1);
        JTextField lastNameField = addFormField(panel, gbc, "Last Name:", 2);
        JTextField emailField = addFormField(panel, gbc, "Email:", 3);
        JTextField phoneField = addFormField(panel, gbc, "Phone:", 4);

        JLabel genderLabel = new JLabel("Gender:");
        genderLabel.setFont(DashboardFrame.LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 1;
        panel.add(genderLabel, gbc);
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        genderCombo.setFont(DashboardFrame.FIELD_FONT);
        gbc.gridx = 1;
        panel.add(genderCombo, gbc);

        JTextField dobField = addFormField(panel, gbc, "Date of Birth (YYYY-MM-DD):", 6);

        JLabel deptLabel = new JLabel("Department:");
        deptLabel.setFont(DashboardFrame.LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 7;
        panel.add(deptLabel, gbc);
        List<Department> departments = departmentDAO.getAllDepartments();
        JComboBox<Department> deptCombo = new JComboBox<>(departments.toArray(new Department[0]));
        deptCombo.setFont(DashboardFrame.FIELD_FONT);
        gbc.gridx = 1;
        panel.add(deptCombo, gbc);

        JTextField designationField = addFormField(panel, gbc, "Designation:", 8);
        JTextField dojField = addFormField(panel, gbc, "Date of Joining (YYYY-MM-DD):", 9);
        JTextField addressField = addFormField(panel, gbc, "Address:", 10);

        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setFont(DashboardFrame.LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = 11;
        panel.add(statusLabel, gbc);
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Active", "Inactive", "Terminated"});
        statusCombo.setFont(DashboardFrame.FIELD_FONT);
        gbc.gridx = 1;
        panel.add(statusCombo, gbc);

        if (!isEdit) {
            empCodeField.setText(employeeDAO.generateEmpCode());
            empCodeField.setEditable(false);
        }

        if (isEdit) {
            empCodeField.setText(existingEmp.getEmpCode());
            empCodeField.setEditable(false);
            firstNameField.setText(existingEmp.getFirstName());
            lastNameField.setText(existingEmp.getLastName());
            emailField.setText(existingEmp.getEmail());
            phoneField.setText(existingEmp.getPhone());
            genderCombo.setSelectedItem(existingEmp.getGender());
            if (existingEmp.getDateOfBirth() != null)
                dobField.setText(existingEmp.getDateOfBirth().toString());
            for (int i = 0; i < deptCombo.getItemCount(); i++) {
                if (deptCombo.getItemAt(i).getId() == existingEmp.getDepartmentId()) {
                    deptCombo.setSelectedIndex(i);
                    break;
                }
            }
            designationField.setText(existingEmp.getDesignation());
            if (existingEmp.getDateOfJoining() != null)
                dojField.setText(existingEmp.getDateOfJoining().toString());
            addressField.setText(existingEmp.getAddress());
            statusCombo.setSelectedItem(existingEmp.getStatus());
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        JButton saveBtn = DashboardFrame.createStyledButton(isEdit ? "Update" : "Save", DashboardFrame.SUCCESS);
        JButton cancelBtn = DashboardFrame.createStyledButton("Cancel", DashboardFrame.DANGER);

        saveBtn.addActionListener(e -> {
            if (firstNameField.getText().trim().isEmpty() || lastNameField.getText().trim().isEmpty()
                    || emailField.getText().trim().isEmpty() || dojField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "First Name, Last Name, Email, and Joining Date are required.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                Employee emp = isEdit ? existingEmp : new Employee();
                emp.setEmpCode(empCodeField.getText().trim());
                emp.setFirstName(firstNameField.getText().trim());
                emp.setLastName(lastNameField.getText().trim());
                emp.setEmail(emailField.getText().trim());
                emp.setPhone(phoneField.getText().trim());
                emp.setGender((String) genderCombo.getSelectedItem());
                if (!dobField.getText().trim().isEmpty())
                    emp.setDateOfBirth(Date.valueOf(dobField.getText().trim()));
                emp.setDepartmentId(((Department) deptCombo.getSelectedItem()).getId());
                emp.setDesignation(designationField.getText().trim());
                emp.setDateOfJoining(Date.valueOf(dojField.getText().trim()));
                emp.setAddress(addressField.getText().trim());
                emp.setStatus((String) statusCombo.getSelectedItem());

                boolean success;
                if (isEdit) {
                    success = employeeDAO.updateEmployee(emp);
                } else {
                    success = employeeDAO.addEmployee(emp);
                }

                if (success) {
                    JOptionPane.showMessageDialog(dialog,
                            "Employee " + (isEdit ? "updated" : "added") + " successfully!",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshTable();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Operation failed. Check for duplicate email/code.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid date format. Use YYYY-MM-DD.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancelBtn.addActionListener(e -> dialog.dispose());

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 12; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 5, 5);
        panel.add(buttonPanel, gbc);

        dialog.add(new JScrollPane(panel));
        dialog.setVisible(true);
    }

    private JTextField addFormField(JPanel panel, GridBagConstraints gbc, String label, int row) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(DashboardFrame.LABEL_FONT);
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.3;
        panel.add(lbl, gbc);

        JTextField field = new JTextField();
        field.setFont(DashboardFrame.FIELD_FONT);
        field.setPreferredSize(new Dimension(250, 30));
        gbc.gridx = 1; gbc.weightx = 0.7;
        panel.add(field, gbc);
        return field;
    }

    void deleteEmployee(int row) {
        int empId = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(parent,
                "Are you sure you want to delete employee: " + name + "?\nThis will also delete their salary and leave records.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (employeeDAO.deleteEmployee(empId)) {
                JOptionPane.showMessageDialog(parent, "Employee deleted successfully.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshTable();
            } else {
                JOptionPane.showMessageDialog(parent, "Failed to delete employee.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    void editEmployee(int row) {
        int empId = (int) tableModel.getValueAt(row, 0);
        Employee emp = employeeDAO.getEmployeeById(empId);
        if (emp != null) showAddEditDialog(emp);
    }

    // Custom button renderer for table
    static class ButtonRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private final JButton editBtn = new JButton("Edit");
        private final JButton deleteBtn = new JButton("Delete");

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 2));
            styleSmallButton(editBtn, DashboardFrame.PRIMARY);
            styleSmallButton(deleteBtn, DashboardFrame.DANGER);
            add(editBtn);
            add(deleteBtn);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
            return this;
        }
    }

    static class ButtonEditor extends DefaultCellEditor {
        private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
        private final JButton editBtn = new JButton("Edit");
        private final JButton deleteBtn = new JButton("Delete");
        private int currentRow;
        private EmployeePanel empPanel;

        public ButtonEditor(EmployeePanel empPanel) {
            super(new JCheckBox());
            this.empPanel = empPanel;

            styleSmallButton(editBtn, DashboardFrame.PRIMARY);
            editBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            styleSmallButton(deleteBtn, DashboardFrame.DANGER);
            deleteBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            panel.add(editBtn);
            panel.add(deleteBtn);

            editBtn.addActionListener(e -> {
                fireEditingStopped();
                empPanel.editEmployee(currentRow);
            });
            deleteBtn.addActionListener(e -> {
                fireEditingStopped();
                empPanel.deleteEmployee(currentRow);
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
        public Object getCellEditorValue() { return "Edit / Delete"; }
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
