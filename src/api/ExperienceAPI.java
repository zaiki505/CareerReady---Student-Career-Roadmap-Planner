package api;

import model.Experience;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import db.DBConnection;

public class ExperienceAPI {

    public boolean addExperience(Experience exp) {
        String sql = "INSERT INTO experiences (user_id, experience_type, title, company_organization, duration_months, description) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        DBConnection.clearLastError();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, exp.getUserId());
            ps.setString(2, exp.getExperienceType());
            ps.setString(3, exp.getTitle());
            ps.setString(4, exp.getCompanyOrganization());
            ps.setInt(5, exp.getDurationMonths());
            ps.setString(6, exp.getDescription());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.setLastError(e.getMessage());
            return false;
        }
    }

    public List<Experience> getActiveExperiencesByUser(int userId) {
        String sql = "SELECT * FROM experiences WHERE user_id = ? AND is_deleted = 0";
        return queryExperiences(sql, userId);
    }

    public List<Experience> searchExperiences(int userId, String keyword) {
        String sql = "SELECT * FROM experiences WHERE user_id = ? AND is_deleted = 0 "
                   + "AND (title LIKE ? OR experience_type LIKE ? OR company_organization LIKE ?)";
        List<Experience> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            String like = "%" + keyword + "%";
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapExperience(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateExperience(Experience exp) {
        String sql = "UPDATE experiences SET experience_type = ?, title = ?, company_organization = ?, "
                   + "duration_months = ?, description = ? WHERE experience_id = ?";
        DBConnection.clearLastError();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, exp.getExperienceType());
            ps.setString(2, exp.getTitle());
            ps.setString(3, exp.getCompanyOrganization());
            ps.setInt(4, exp.getDurationMonths());
            ps.setString(5, exp.getDescription());
            ps.setInt(6, exp.getExperienceId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.setLastError(e.getMessage());
            return false;
        }
    }

    public boolean softDeleteExperience(int experienceId) {
        String sql = "UPDATE experiences SET is_deleted = 1 WHERE experience_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, experienceId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private List<Experience> queryExperiences(String sql, int userId) {
        List<Experience> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapExperience(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Experience mapExperience(ResultSet rs) throws SQLException {
        return new Experience(
            rs.getInt("experience_id"),
            rs.getInt("user_id"),
            rs.getString("experience_type"),
            rs.getString("title"),
            rs.getString("company_organization"),
            rs.getInt("duration_months"),
            rs.getString("description"),
            rs.getInt("is_deleted")
        );
    }
}
