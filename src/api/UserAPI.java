package api;

import model.User;

import java.sql.*;

import db.DBConnection;

public class UserAPI {

    public boolean usernameExists(String username) {
        String sql = "SELECT 1 FROM users WHERE username = ? AND is_deleted = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (username, password, full_name, cgpa, email, course, faculty, current_year, career_interest) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());
            ps.setDouble(4, user.getCgpa());
            ps.setString(5, user.getEmail());
            ps.setString(6, user.getCourse());
            ps.setString(7, user.getFaculty());
            ps.setInt(8, user.getCurrentYear());
            ps.setString(9, user.getCareerInterest());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public User loginUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND is_deleted = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapUser(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateProfile(User user) {
        String sql = "UPDATE users SET full_name = ?, password = ?, email = ?, course = ?, "
                   + "faculty = ?, current_year = ?, cgpa = ?, career_interest = ? WHERE user_id = ? AND is_deleted = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getCourse());
            ps.setString(5, user.getFaculty());
            ps.setInt(6, user.getCurrentYear());
            ps.setDouble(7, user.getCgpa());
            ps.setString(8, user.getCareerInterest());
            ps.setInt(9, user.getUserId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean softDeleteUser(int userId) {
        String sql = "UPDATE users SET is_deleted = 1 WHERE user_id = ? AND is_deleted = 0";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("user_id"),
            rs.getString("username"),
            rs.getString("password"),
            rs.getString("full_name"),
            rs.getDouble("cgpa"),
            rs.getString("email"),
            rs.getString("course"),
            rs.getString("faculty"),
            rs.getInt("current_year"),
            rs.getString("career_interest"),
            rs.getInt("is_deleted")
        );
    }
}
