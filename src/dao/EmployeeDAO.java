package dao;

import model.Employee;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    public boolean addEmployee(Employee emp) {
        String sql = "INSERT INTO employee (emp_code, first_name, last_name, email, phone, gender, " +
                "date_of_birth, address, department_id, designation, date_of_joining, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getEmpCode());
            ps.setString(2, emp.getFirstName());
            ps.setString(3, emp.getLastName());
            ps.setString(4, emp.getEmail());
            ps.setString(5, emp.getPhone());
            ps.setString(6, emp.getGender());
            ps.setDate(7, emp.getDateOfBirth());
            ps.setString(8, emp.getAddress());
            ps.setInt(9, emp.getDepartmentId());
            ps.setString(10, emp.getDesignation());
            ps.setDate(11, emp.getDateOfJoining());
            ps.setString(12, emp.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateEmployee(Employee emp) {
        String sql = "UPDATE employee SET first_name=?, last_name=?, email=?, phone=?, gender=?, " +
                "date_of_birth=?, address=?, department_id=?, designation=?, date_of_joining=?, status=? " +
                "WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emp.getFirstName());
            ps.setString(2, emp.getLastName());
            ps.setString(3, emp.getEmail());
            ps.setString(4, emp.getPhone());
            ps.setString(5, emp.getGender());
            ps.setDate(6, emp.getDateOfBirth());
            ps.setString(7, emp.getAddress());
            ps.setInt(8, emp.getDepartmentId());
            ps.setString(9, emp.getDesignation());
            ps.setDate(10, emp.getDateOfJoining());
            ps.setString(11, emp.getStatus());
            ps.setInt(12, emp.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteEmployee(int id) {
        String sql = "DELETE FROM employee WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Employee getEmployeeById(int id) {
        String sql = "SELECT e.*, d.name AS dept_name FROM employee e " +
                "LEFT JOIN department d ON e.department_id = d.id WHERE e.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapEmployee(rs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Employee> getAllEmployees() {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT e.*, d.name AS dept_name FROM employee e " +
                "LEFT JOIN department d ON e.department_id = d.id ORDER BY e.first_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                employees.add(mapEmployee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return employees;
    }

    public List<Employee> searchEmployees(String keyword) {
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT e.*, d.name AS dept_name FROM employee e " +
                "LEFT JOIN department d ON e.department_id = d.id " +
                "WHERE e.emp_code LIKE ? OR e.first_name LIKE ? OR e.last_name LIKE ? " +
                "OR e.email LIKE ? OR d.name LIKE ? ORDER BY e.first_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            for (int i = 1; i <= 5; i++) ps.setString(i, pattern);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                employees.add(mapEmployee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return employees;
    }

    public int getEmployeeCount() {
        String sql = "SELECT COUNT(*) FROM employee WHERE status = 'Active'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public String generateEmpCode() {
        String sql = "SELECT emp_code FROM employee ORDER BY id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                String lastCode = rs.getString("emp_code");
                int num = Integer.parseInt(lastCode.replace("EMP", "")) + 1;
                return String.format("EMP%04d", num);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "EMP0001";
    }

    private Employee mapEmployee(ResultSet rs) throws SQLException {
        Employee emp = new Employee();
        emp.setId(rs.getInt("id"));
        emp.setEmpCode(rs.getString("emp_code"));
        emp.setFirstName(rs.getString("first_name"));
        emp.setLastName(rs.getString("last_name"));
        emp.setEmail(rs.getString("email"));
        emp.setPhone(rs.getString("phone"));
        emp.setGender(rs.getString("gender"));
        emp.setDateOfBirth(rs.getDate("date_of_birth"));
        emp.setAddress(rs.getString("address"));
        emp.setDepartmentId(rs.getInt("department_id"));
        emp.setDepartmentName(rs.getString("dept_name"));
        emp.setDesignation(rs.getString("designation"));
        emp.setDateOfJoining(rs.getDate("date_of_joining"));
        emp.setStatus(rs.getString("status"));
        emp.setCreatedAt(rs.getTimestamp("created_at"));
        emp.setUpdatedAt(rs.getTimestamp("updated_at"));
        return emp;
    }
}
