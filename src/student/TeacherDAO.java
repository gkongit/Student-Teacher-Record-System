package student;

import java.sql.*;
import java.util.*;

public class TeacherDAO {
    public static void insertTeacher(Teacher t) {
        String query = "INSERT INTO teachers (name, esn, department, email, experience, designation) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getEsn());
            ps.setString(3, t.getDepartment());
            ps.setString(4, t.getEmail());
            ps.setDouble(5, t.getExperience());
            ps.setString(6, t.getDesignation());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static boolean existsByEsn(String esn) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT 1 FROM teachers WHERE esn = ?")) {
            stmt.setString(1, esn);
            ResultSet rs = stmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static void updateTeacher(Teacher t) {
        String query = "UPDATE teachers SET name = ?, department = ?, email = ?, experience = ?, designation = ? WHERE esn = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, t.getName());
            ps.setString(2, t.getDepartment());
            ps.setString(3, t.getEmail());
            ps.setDouble(4, t.getExperience());
            ps.setString(5, t.getDesignation());
            ps.setString(6, t.getEsn());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteTeacherByEsn(String esn) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM teachers WHERE esn = ?")) {
            stmt.setString(1, esn);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static List<Teacher> getAllTeachers() {
        List<Teacher> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT * FROM teachers");
            while (rs.next()) {
                list.add(new Teacher(
                    rs.getString("name"),
                    rs.getString("esn"),
                    rs.getString("department"),
                    rs.getString("email"),
                    rs.getDouble("experience"),
                    rs.getString("designation")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
