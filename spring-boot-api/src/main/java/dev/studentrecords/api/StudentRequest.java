package dev.studentrecords.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Size(max = 100) String program) {

    public StudentRequest {
        name = strip(name);
        email = strip(email);
        program = strip(program);
    }

    private static String strip(String value) {
        return value == null ? null : value.strip();
    }
}
