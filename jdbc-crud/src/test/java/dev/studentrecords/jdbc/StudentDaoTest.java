package dev.studentrecords.jdbc;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;

import static org.junit.jupiter.api.Assertions.*;

class StudentDaoTest {
    @Test
    void exerciseCrudAgainstTheSharedSchema() throws Exception {
        String url = "jdbc:h2:mem:jdbcstudents;MODE=MySQL";
        try (var connection = DriverManager.getConnection(url, "sa", "");
             var statement = connection.createStatement()) {
            statement.execute(Files.readString(Path.of("../database/schema.sql")));
            StudentDao dao = new StudentDao(url, "sa", "");
            assertTrue(dao.list().isEmpty());
            long id = dao.create(new StudentInput("Asha Sharma", "asha@example.com", "CSE"));
            assertTrue(id > 0);
            assertEquals(new Student(id, "Asha Sharma", "asha@example.com", "CSE"), dao.find(id).orElseThrow());
            assertEquals(1, dao.list().size());
            assertTrue(dao.update(id, new StudentInput("Asha Sharma", "asha@example.com", "IT")));
            assertEquals("IT", dao.find(id).orElseThrow().program());
            assertTrue(dao.delete(id));
            assertTrue(dao.find(id).isEmpty());
            assertFalse(dao.delete(id));
            assertFalse(dao.update(id, new StudentInput("Asha Sharma", "asha@example.com", "CSE")));
        }
    }

    @Test
    void rejectsBlankOrInvalidStudentInput() {
        assertThrows(IllegalArgumentException.class, () -> new StudentInput(" ", "asha@example.com", "CSE"));
        assertThrows(IllegalArgumentException.class, () -> new StudentInput("Asha", "invalid", "CSE"));
    }
}
