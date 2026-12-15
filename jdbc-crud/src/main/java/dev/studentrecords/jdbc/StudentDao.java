package dev.studentrecords.jdbc;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

final class StudentDao {
    private final String url;
    private final String user;
    private final String password;

    StudentDao(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    long create(StudentInput student) throws SQLException {
        String sql = "INSERT INTO students (name, email, program) VALUES (?, ?, ?)";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindFields(stmt, student);
            stmt.executeUpdate();
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
                throw new SQLException("Database did not return a student ID.");
            }
        }
    }

    Optional<Student> find(long id) throws SQLException {
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(
                "SELECT id, name, email, program FROM students WHERE id = ?")) {
            stmt.setLong(1, id);
            try (ResultSet rows = stmt.executeQuery()) {
                return rows.next() ? Optional.of(read(rows)) : Optional.empty();
            }
        }
    }

    List<Student> list() throws SQLException {
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(
                "SELECT id, name, email, program FROM students ORDER BY id");
             ResultSet rows = stmt.executeQuery()) {
            List<Student> students = new ArrayList<>();
            while (rows.next()) students.add(read(rows));
            return students;
        }
    }

    boolean update(long id, StudentInput student) throws SQLException {
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(
                "UPDATE students SET name = ?, email = ?, program = ? WHERE id = ?")) {
            bindFields(stmt, student);
            stmt.setLong(4, id);
            return stmt.executeUpdate() > 0;
        }
    }

    boolean delete(long id) throws SQLException {
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(
                "DELETE FROM students WHERE id = ?")) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        }
    }

    private static void bindFields(PreparedStatement stmt, StudentInput student) throws SQLException {
        stmt.setString(1, student.name());
        stmt.setString(2, student.email());
        stmt.setString(3, student.program());
    }

    private static Student read(ResultSet rows) throws SQLException {
        return new Student(rows.getLong("id"), rows.getString("name"),
                rows.getString("email"), rows.getString("program"));
    }
}
