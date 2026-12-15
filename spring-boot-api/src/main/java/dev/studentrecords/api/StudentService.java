package dev.studentrecords.api;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
class StudentService {
    private final StudentRepository students;

    StudentService(StudentRepository students) {
        this.students = students;
    }

    @Transactional
    public StudentResponse create(StudentRequest request) {
        return StudentResponse.from(students.save(new Student(request.name(), request.email(), request.program())));
    }

    public List<StudentResponse> list() {
        return students.findAll(Sort.by("id")).stream().map(StudentResponse::from).toList();
    }

    public Optional<StudentResponse> get(long id) {
        return students.findById(id).map(StudentResponse::from);
    }

    @Transactional
    public Optional<StudentResponse> update(long id, StudentRequest request) {
        return students.findById(id).map(student -> {
            student.update(request.name(), request.email(), request.program());
            // Hibernate flushes changes to this managed entity when the transaction commits.
            return StudentResponse.from(student);
        });
    }

    @Transactional
    public boolean delete(long id) {
        var student = students.findById(id);
        student.ifPresent(students::delete);
        return student.isPresent();
    }
}
