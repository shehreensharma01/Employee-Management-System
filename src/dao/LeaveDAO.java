package dao;

import model.LeaveRequest;
import model.LeaveType;
import util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeaveDAO {

    public List<LeaveType> getAllLeaveTypes() {
        List<LeaveType> types = new ArrayList<>();
        String sql = "SELECT * FROM leave_type ORDER BY name";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                LeaveType lt = new LeaveType();
                lt.setId(rs.getInt("id"));
                lt.setName(rs.getString("name"));
                lt.setMaxDaysPerYear(rs.getInt("max_days_per_year"));
                lt.setDescription(rs.getString("description"));
                types.add(lt);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return types;
    }

    public boolean addLeaveRequest(LeaveRequest lr) {
        String sql = "INSERT INTO leave_request (employee_id, leave_type_id, start_date, end_date, " +
                "total_days, reason, status) VALUES (?, ?, ?, ?, ?, ?, 'Pending')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, lr.getEmployeeId());
            ps.setInt(2, lr.getLeaveTypeId());
            ps.setDate(3, lr.getStartDate());
            ps.setDate(4, lr.getEndDate());
            ps.setInt(5, lr.getTotalDays());
            ps.setString(6, lr.getReason());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateLeaveStatus(int leaveId, String status, int adminId) {
        String sql = "UPDATE leave_request SET status = ?, reviewed_on = NOW(), reviewed_by = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, adminId);
            ps.setInt(3, leaveId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<LeaveRequest> getAllLeaveRequests() {
        List<LeaveRequest> requests = new ArrayList<>();
        String sql = "SELECT lr.*, CONCAT(e.first_name, ' ', e.last_name) AS emp_name, " +
                "e.emp_code, lt.name AS leave_type_name " +
                "FROM leave_request lr " +
                "JOIN employee e ON lr.employee_id = e.id " +
                "JOIN leave_type lt ON lr.leave_type_id = lt.id " +
                "ORDER BY lr.applied_on DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) requests.add(mapLeaveRequest(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public List<LeaveRequest> getLeavesByEmployee(int employeeId) {
        List<LeaveRequest> requests = new ArrayList<>();
        String sql = "SELECT lr.*, CONCAT(e.first_name, ' ', e.last_name) AS emp_name, " +
                "e.emp_code, lt.name AS leave_type_name " +
                "FROM leave_request lr " +
                "JOIN employee e ON lr.employee_id = e.id " +
                "JOIN leave_type lt ON lr.leave_type_id = lt.id " +
                "WHERE lr.employee_id = ? ORDER BY lr.applied_on DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) requests.add(mapLeaveRequest(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public List<LeaveRequest> getPendingLeaves() {
        List<LeaveRequest> requests = new ArrayList<>();
        String sql = "SELECT lr.*, CONCAT(e.first_name, ' ', e.last_name) AS emp_name, " +
                "e.emp_code, lt.name AS leave_type_name " +
                "FROM leave_request lr " +
                "JOIN employee e ON lr.employee_id = e.id " +
                "JOIN leave_type lt ON lr.leave_type_id = lt.id " +
                "WHERE lr.status = 'Pending' ORDER BY lr.applied_on DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) requests.add(mapLeaveRequest(rs));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public int getLeavesTakenByType(int employeeId, int leaveTypeId, int year) {
        String sql = "SELECT COALESCE(SUM(total_days), 0) FROM leave_request " +
                "WHERE employee_id = ? AND leave_type_id = ? AND status = 'Approved' " +
                "AND YEAR(start_date) = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setInt(2, leaveTypeId);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public int getPendingLeaveCount() {
        String sql = "SELECT COUNT(*) FROM leave_request WHERE status = 'Pending'";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean deleteLeaveRequest(int id) {
        String sql = "DELETE FROM leave_request WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private LeaveRequest mapLeaveRequest(ResultSet rs) throws SQLException {
        LeaveRequest lr = new LeaveRequest();
        lr.setId(rs.getInt("id"));
        lr.setEmployeeId(rs.getInt("employee_id"));
        lr.setEmployeeName(rs.getString("emp_name"));
        lr.setEmpCode(rs.getString("emp_code"));
        lr.setLeaveTypeId(rs.getInt("leave_type_id"));
        lr.setLeaveTypeName(rs.getString("leave_type_name"));
        lr.setStartDate(rs.getDate("start_date"));
        lr.setEndDate(rs.getDate("end_date"));
        lr.setTotalDays(rs.getInt("total_days"));
        lr.setReason(rs.getString("reason"));
        lr.setStatus(rs.getString("status"));
        lr.setAppliedOn(rs.getTimestamp("applied_on"));
        lr.setReviewedOn(rs.getTimestamp("reviewed_on"));
        lr.setReviewedBy(rs.getInt("reviewed_by"));
        return lr;
    }
}
