package org.radis.Service;



import org.radis.Model.Student;
import org.radis.Repository.StudentRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    // 🟢 Fetch with Cache
    @Cacheable(value = "students", key = "#id")
    public Student getStudent(Long id) {
        System.out.println("🎯 Fetching student from DB...");
        return repository.findById(id).orElse(null);
    }

    // 🟢 Save new Student (also updates cache)
    @CachePut(value = "students", key = "#result.id")
    public Student saveStudent(Student student) {
        return repository.save(student);
    }

    // 🟢 Update Student (also updates cache)
    @CachePut(value = "students", key = "#student.id")
    public Student updateStudent(Student student) {
        Optional<Student> existing = repository.findById(student.getId());
        if (existing.isPresent()) {
            Student s = existing.get();
            s.setName(student.getName());
            s.setDepartment(student.getDepartment());
            s.setEmail(student.getEmail());
            return repository.save(s);
        }
        return null;
    }

    // 🟢 Delete Student (also removes from cache)
    @CacheEvict(value = "students", key = "#id")
    public void deleteStudent(Long id) {
        repository.deleteById(id);
    }

    // 🟢 Fetch all
    public List<Student> getAllStudents() {
        return repository.findAll();
    }
}
