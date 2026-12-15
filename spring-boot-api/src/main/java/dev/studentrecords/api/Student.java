package dev.studentrecords.api;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(nullable = false, length = 100)
    private String program;

    protected Student() { }

    Student(String name, String email, String program) {
        update(name, email, program);
    }

    void update(String name, String email, String program) {
        this.name = name;
        this.email = email;
        this.program = program;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getProgram() { return program; }
}
