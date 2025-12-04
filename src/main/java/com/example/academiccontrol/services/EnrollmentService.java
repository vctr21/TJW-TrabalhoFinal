package com.example.academiccontrol.services;

import com.example.academiccontrol.config.exception.BusinessException;
import com.example.academiccontrol.config.exception.ResourceNotFoundException;
import com.example.academiccontrol.entities.Discipline;
import com.example.academiccontrol.entities.Enrollment;
import com.example.academiccontrol.entities.Student;
import com.example.academiccontrol.repositories.EnrollmentRepository;
import com.example.academiccontrol.security.CurrentUserProvider;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentService studentService;
    private final DisciplineService disciplineService;
    private final CurrentUserProvider currentUserProvider;

    public EnrollmentService(
            EnrollmentRepository enrollmentRepository,
            StudentService studentService,
            DisciplineService disciplineService,
            CurrentUserProvider currentUserProvider) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentService = studentService;
        this.disciplineService = disciplineService;
        this.currentUserProvider = currentUserProvider;
    }

    public List<Enrollment> findAll() {
        return enrollmentRepository.findAll();
    }

    public Enrollment getById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
    }

    @Transactional
    public Enrollment create(Long studentId, Long disciplineId, Enrollment enrollment) {
        Student student = studentService.getById(studentId);
        Discipline discipline = disciplineService.getById(disciplineId);
        validateUniqueEnrollment(student, discipline, null);
        enrollment.setStudent(student);
        enrollment.setDiscipline(discipline);
        enrollment.setEnrollmentDate(enrollment.getEnrollmentDate() == null
                ? LocalDate.now()
                : enrollment.getEnrollmentDate());
        enrollment.setCreatedBy(currentUserProvider.getCurrentUsername());
        return enrollmentRepository.save(enrollment);
    }

    @Transactional
    public Enrollment update(Long id, Long studentId, Long disciplineId, Enrollment updated) {
        Enrollment existing = getById(id);
        Student student = studentService.getById(studentId);
        Discipline discipline = disciplineService.getById(disciplineId);
        validateUniqueEnrollment(student, discipline, id);

        existing.setStudent(student);
        existing.setDiscipline(discipline);
        existing.setEnrollmentDate(updated.getEnrollmentDate());
        existing.setStatus(updated.getStatus());
        existing.setFinalGrade(updated.getFinalGrade());
        return enrollmentRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Enrollment enrollment = getById(id);
        enrollmentRepository.delete(enrollment);
    }

    private void validateUniqueEnrollment(Student student, Discipline discipline, Long currentId) {
        enrollmentRepository.findByStudentAndDiscipline(student, discipline).ifPresent(existing -> {
            if (currentId == null || !existing.getId().equals(currentId)) {
                throw new BusinessException("Student already enrolled in this discipline");
            }
        });
    }
}
