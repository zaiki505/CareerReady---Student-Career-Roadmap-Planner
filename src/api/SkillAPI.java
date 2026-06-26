package api;

import model.Skill;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import db.DBConnection;

public class SkillAPI {

    public boolean addSkill(Skill skill) {
        String sql = "INSERT INTO skills (user_id, skill_name, proficiency_level) VALUES (?, ?, ?)";
        DBConnection.clearLastError();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, skill.getUserId());
            ps.setString(2, skill.getSkillName());
            ps.setInt(3, skill.getProficiencyLevel());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.setLastError(e.getMessage());
            return false;
        }
    }

    public List<Skill> getActiveSkillsByUser(int userId) {
        List<Skill> list = new ArrayList<>();
        String sql = "SELECT * FROM skills WHERE user_id = ? AND is_deleted = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Skill(
                        rs.getInt("skill_id"),
                        rs.getInt("user_id"),
                        rs.getString("skill_name"),
                        rs.getInt("proficiency_level"),
                        rs.getInt("is_deleted")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateSkill(Skill skill) {
        String sql = "UPDATE skills SET skill_name = ?, proficiency_level = ? WHERE skill_id = ?";
        DBConnection.clearLastError();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, skill.getSkillName());
            ps.setInt(2, skill.getProficiencyLevel());
            ps.setInt(3, skill.getSkillId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.setLastError(e.getMessage());
            return false;
        }
    }

    public boolean softDeleteSkill(int skillId) {
        String sql = "UPDATE skills SET is_deleted = 1 WHERE skill_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, skillId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Skill> searchSkills(int userId, String keyword) {
        List<Skill> list = new ArrayList<>();
        String sql = "SELECT * FROM skills WHERE user_id = ? AND is_deleted = 0 AND skill_name LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Skill(
                        rs.getInt("skill_id"),
                        rs.getInt("user_id"),
                        rs.getString("skill_name"),
                        rs.getInt("proficiency_level"),
                        rs.getInt("is_deleted")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}