package com.example.academiccontrol.repositories;

import java.util.Optional;
import com.example.academiccontrol.entities.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByRegistration(String registration);

    Optional<Student> findByRegistration(String registration);
}
