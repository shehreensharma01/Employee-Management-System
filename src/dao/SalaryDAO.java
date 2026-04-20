package dao;

import model.Salary;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalaryDAO {

    public boolean addSalary(Salary salary) {
        String sql = "INSERT INTO salary (employee_id, basic_salary, hra, da, medical_allowance, " +
                "travel_allowance, pf_deduction, tax_deduction, other_deductions, pay_month, pay_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, salary.getEmployeeId());
            ps.setDouble(2, salary.getBasicSalary());
            ps.setDouble(3, salary.getHra());
            ps.setDouble(4, salary.getDa());
            ps.setDouble(5, salary.getMedicalAllowance());
            ps.setDouble(6, salary.getTravelAllowance());
            ps.setDouble(7, salary.getPfDeduction());
            ps.setDouble(8, salary.getTaxDeduction());
            ps.setDouble(9, salary.getOtherDeductions());
            ps.setString(10, salary.getPayMonth());
            ps.setDate(11, salary.getPayDate());
            ps.setString(12, salary.getStatus());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateSalaryStatus(int salaryId, String status) {
        String sql = "UPDATE salary SET status = ?, pay_date = CURRENT_DATE WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, salaryId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Salary> getSalariesByEmployee(int employeeId) {
        List<Salary> salaries = new ArrayList<>();
        String sql = "SELECT s.*, CONCAT(e.first_name, ' ', e.last_name) AS emp_name, e.emp_code " +
                "FROM salary s JOIN employee e ON s.employee_id = e.id " +
                "WHERE s.employee_id = ? ORDER BY s.pay_month DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) salaries.add(mapSalary(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salaries;
    }

    public List<Salary> getAllSalaries() {
        List<Salary> salaries = new ArrayList<>();
        String sql = "SELECT s.*, CONCAT(e.first_name, ' ', e.last_name) AS emp_name, e.emp_code " +
                "FROM salary s JOIN employee e ON s.employee_id = e.id ORDER BY s.pay_month DESC, e.first_name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) salaries.add(mapSalary(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salaries;
    }

    public List<Salary> getSalariesByMonth(String payMonth) {
        List<Salary> salaries = new ArrayList<>();
        String sql = "SELECT s.*, CONCAT(e.first_name, ' ', e.last_name) AS emp_name, e.emp_code " +
                "FROM salary s JOIN employee e ON s.employee_id = e.id " +
                "WHERE s.pay_month = ? ORDER BY e.first_name";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, payMonth);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) salaries.add(mapSalary(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return salaries;
    }

    public double getTotalPayroll(String payMonth) {
        String sql = "SELECT COALESCE(SUM(net_salary), 0) FROM salary WHERE pay_month = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, payMonth);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean deleteSalary(int id) {
        String sql = "DELETE FROM salary WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Salary mapSalary(ResultSet rs) throws SQLException {
        Salary s = new Salary();
        s.setId(rs.getInt("id"));
        s.setEmployeeId(rs.getInt("employee_id"));
        s.setEmployeeName(rs.getString("emp_name"));
        s.setEmpCode(rs.getString("emp_code"));
        s.setBasicSalary(rs.getDouble("basic_salary"));
        s.setHra(rs.getDouble("hra"));
        s.setDa(rs.getDouble("da"));
        s.setMedicalAllowance(rs.getDouble("medical_allowance"));
        s.setTravelAllowance(rs.getDouble("travel_allowance"));
        s.setPfDeduction(rs.getDouble("pf_deduction"));
        s.setTaxDeduction(rs.getDouble("tax_deduction"));
        s.setOtherDeductions(rs.getDouble("other_deductions"));
        s.setNetSalary(rs.getDouble("net_salary"));
        s.setPayMonth(rs.getString("pay_month"));
        s.setPayDate(rs.getDate("pay_date"));
        s.setStatus(rs.getString("status"));
        s.setCreatedAt(rs.getTimestamp("created_at"));
        return s;
    }
}
