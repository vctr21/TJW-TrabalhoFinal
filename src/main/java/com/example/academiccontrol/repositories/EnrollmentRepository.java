package com.example.academiccontrol.repositories;

import com.example.academiccontrol.entities.Discipline;
import com.example.academiccontrol.entities.Enrollment;
import com.example.academiccontrol.entities.Student;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    @Override
    @EntityGraph(attributePaths = {"student", "discipline"})
    List<Enrollment> findAll();

    @Override
    @EntityGraph(attributePaths = {"student", "discipline"})
    Optional<Enrollment> findById(Long id);

    boolean existsByStudentAndDiscipline(Student student, Discipline discipline);

    Optional<Enrollment> findByStudentAndDiscipline(Student student, Discipline discipline);

    List<Enrollment> findByStudent(Student student);

    void deleteByStudent(Student student);
}
