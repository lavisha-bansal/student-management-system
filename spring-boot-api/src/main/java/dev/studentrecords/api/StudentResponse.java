package dev.studentrecords.api;

public record StudentResponse(Long id, String name, String email, String program) {
    static StudentResponse from(Student student) {
        return new StudentResponse(student.getId(), student.getName(), student.getEmail(), student.getProgram());
    }
}
