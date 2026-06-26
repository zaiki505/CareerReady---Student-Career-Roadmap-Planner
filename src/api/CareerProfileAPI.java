package api;

import model.CareerProfile;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import db.DBConnection;

public class CareerProfileAPI {

    public List<CareerProfile> getAllProfiles() {
        List<CareerProfile> list = new ArrayList<>();
        String sql = "SELECT * FROM career_profiles";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new CareerProfile(
                    rs.getInt("profile_id"),
                    rs.getString("title"),
                    rs.getString("required_skills"),
                    rs.getDouble("min_cgpa")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean logReadinessScore(int userId, int profileId, double score) {
        String sql = "INSERT INTO readiness_history (user_id, profile_id, calculated_score) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, profileId);
            ps.setDouble(3, score);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Map<String, Double> getReadinessHistory(int userId) {
        Map<String, Double> history = new LinkedHashMap<>();
        String sql = "SELECT calculated_score, recorded_at FROM readiness_history "
                   + "WHERE user_id = ? ORDER BY recorded_at ASC, history_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                int idx = 1;
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("recorded_at");
                    String label = (ts != null) ? ts.toString().substring(0, 16) : ("#" + idx);
                    history.put(idx + ". " + label, rs.getDouble("calculated_score"));
                    idx++;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return history;
    }
}
