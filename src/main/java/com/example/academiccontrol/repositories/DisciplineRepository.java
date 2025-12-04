package com.example.academiccontrol.repositories;

import com.example.academiccontrol.entities.Discipline;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisciplineRepository extends JpaRepository<Discipline, Long> {

    boolean existsByCode(String code);

    Optional<Discipline> findByCode(String code);
}
