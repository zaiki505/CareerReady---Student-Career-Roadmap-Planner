package api;

import model.Certification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import db.DBConnection;

public class CertificationAPI {

    public boolean addCertification(Certification cert) {
        String sql = "INSERT INTO certifications (user_id, cert_name, issue_date) VALUES (?, ?, ?)";
        DBConnection.clearLastError();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cert.getUserId());
            ps.setString(2, cert.getCertName());
            ps.setString(3, cert.getIssueDate());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.setLastError(e.getMessage());
            return false;
        }
    }

    public List<Certification> getActiveCertificationsByUser(int userId) {
        List<Certification> list = new ArrayList<>();
        String sql = "SELECT * FROM certifications WHERE user_id = ? AND is_deleted = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Certification(
                        rs.getInt("cert_id"),
                        rs.getInt("user_id"),
                        rs.getString("cert_name"),
                        rs.getString("issue_date"),
                        rs.getInt("is_deleted")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateCertification(Certification cert) {
        String sql = "UPDATE certifications SET cert_name = ?, issue_date = ? WHERE cert_id = ?";
        DBConnection.clearLastError();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cert.getCertName());
            ps.setString(2, cert.getIssueDate());
            ps.setInt(3, cert.getCertId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            DBConnection.setLastError(e.getMessage());
            return false;
        }
    }

    public List<Certification> searchCertifications(int userId, String keyword) {
        List<Certification> list = new ArrayList<>();
        String sql = "SELECT * FROM certifications WHERE user_id = ? AND is_deleted = 0 AND cert_name LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Certification(
                        rs.getInt("cert_id"),
                        rs.getInt("user_id"),
                        rs.getString("cert_name"),
                        rs.getString("issue_date"),
                        rs.getInt("is_deleted")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean softDeleteCertification(int certId) {
        String sql = "UPDATE certifications SET is_deleted = 1 WHERE cert_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, certId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}