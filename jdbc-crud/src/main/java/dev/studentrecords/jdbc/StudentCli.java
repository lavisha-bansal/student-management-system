package dev.studentrecords.jdbc;

import java.sql.SQLException;
import java.util.Map;

public class StudentCli {
    public static void main(String[] args) {
        if (args.length == 0 || args[0].equals("help")) {
            System.out.println("Commands: create <name> <email> <program> | list | get <id> | "
                    + "update <id> <name> <email> <program> | delete <id>");
            return;
        }
        Map<String, String> env = System.getenv();
        StudentDao dao = new StudentDao(
                env.getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/student_management"),
                env.getOrDefault("DB_USER", "student_app"), env.getOrDefault("DB_PASSWORD", ""));
        try {
            switch (args[0]) {
                case "create" -> {
                    expect(args, 4);
                    System.out.println("Created student #" + dao.create(input(args, 1)));
                }
                case "list" -> {
                    expect(args, 1);
                    dao.list().forEach(System.out::println);
                }
                case "get" -> {
                    expect(args, 2);
                    dao.find(id(args[1])).ifPresentOrElse(System.out::println,
                            () -> System.out.println("Student not found."));
                }
                case "update" -> {
                    expect(args, 5);
                    System.out.println(dao.update(id(args[1]), input(args, 2))
                            ? "Updated student." : "Student not found.");
                }
                case "delete" -> {
                    expect(args, 2);
                    System.out.println(dao.delete(id(args[1])) ? "Deleted student." : "Student not found.");
                }
                default -> throw new IllegalArgumentException("Unknown command. Use help for the command list.");
            }
        } catch (IllegalArgumentException ex) {
            System.err.println(ex.getMessage());
            System.exit(2);
        } catch (SQLException ex) {
            System.err.println("Database operation failed. Verify DB_URL, DB_USER, DB_PASSWORD and the schema.");
            System.exit(1);
        }
    }

    private static StudentInput input(String[] args, int first) {
        return new StudentInput(args[first], args[first + 1], args[first + 2]);
    }

    private static long id(String raw) {
        try {
            long id = Long.parseLong(raw);
            if (id > 0) return id;
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException("Student ID must be a positive whole number.");
    }

    private static void expect(String[] args, int count) {
        if (args.length != count) throw new IllegalArgumentException("Wrong number of arguments. See help.");
    }
}
