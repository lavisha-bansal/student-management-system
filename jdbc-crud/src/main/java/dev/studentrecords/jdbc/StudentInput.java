package dev.studentrecords.jdbc;

record StudentInput(String name, String email, String program) {
    StudentInput {
        name = checked(name, 100, "Name");
        email = checked(email, 254, "Email");
        program = checked(program, 100, "Program");
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
    }

    private static String checked(String value, int max, String label) {
        if (value == null || value.isBlank() || value.strip().length() > max) {
            throw new IllegalArgumentException(label + " must be 1 to " + max + " characters.");
        }
        return value.strip();
    }
}
