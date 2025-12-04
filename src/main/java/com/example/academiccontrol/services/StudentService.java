package com.example.academiccontrol.services;

import com.example.academiccontrol.config.exception.BusinessException;
import com.example.academiccontrol.config.exception.ResourceNotFoundException;
import com.example.academiccontrol.entities.Student;
import com.example.academiccontrol.entities.StudentStatus;
import com.example.academiccontrol.repositories.StudentRepository;
import com.example.academiccontrol.repositories.EnrollmentRepository;
import com.example.academiccontrol.security.CurrentUserProvider;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CurrentUserProvider currentUserProvider;

    public StudentService(
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository,
            CurrentUserProvider currentUserProvider) {
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public Student getById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }

    @Transactional
    public Student create(Student student) {
        if (studentRepository.existsByRegistration(student.getRegistration())) {
            throw new BusinessException("Registration already exists");
        }
        student.setCreatedBy(currentUserProvider.getCurrentUsername());
        return studentRepository.save(student);
    }

    @Transactional
    public Student update(Long id, Student updated) {
        Student existing = getById(id);
        boolean registrationChanged = !existing.getRegistration().equals(updated.getRegistration());
        if (registrationChanged && studentRepository.existsByRegistration(updated.getRegistration())) {
            throw new BusinessException("Registration already exists");
        }
        existing.setName(updated.getName());
        existing.setRegistration(updated.getRegistration());
        existing.setEmail(updated.getEmail());
        existing.setBirthDate(updated.getBirthDate());
        existing.setStatus(updated.getStatus());
        return studentRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Student student = getById(id);
        // remove matrículas relacionadas para não violar FK
        enrollmentRepository.deleteByStudent(student);
        studentRepository.delete(student);
    }
}
