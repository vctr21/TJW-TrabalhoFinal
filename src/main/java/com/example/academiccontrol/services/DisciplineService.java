package com.example.academiccontrol.services;

import com.example.academiccontrol.config.exception.BusinessException;
import com.example.academiccontrol.config.exception.ResourceNotFoundException;
import com.example.academiccontrol.entities.Discipline;
import com.example.academiccontrol.repositories.DisciplineRepository;
import com.example.academiccontrol.security.CurrentUserProvider;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DisciplineService {

    private final DisciplineRepository disciplineRepository;
    private final CurrentUserProvider currentUserProvider;

    public DisciplineService(DisciplineRepository disciplineRepository, CurrentUserProvider currentUserProvider) {
        this.disciplineRepository = disciplineRepository;
        this.currentUserProvider = currentUserProvider;
    }

    public List<Discipline> findAll() {
        return disciplineRepository.findAll();
    }

    public Discipline getById(Long id) {
        return disciplineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Discipline not found"));
    }

    @Transactional
    public Discipline create(Discipline discipline) {
        if (disciplineRepository.existsByCode(discipline.getCode())) {
            throw new BusinessException("Discipline code already exists");
        }
        discipline.setCreatedBy(currentUserProvider.getCurrentUsername());
        return disciplineRepository.save(discipline);
    }

    @Transactional
    public Discipline update(Long id, Discipline updated) {
        Discipline existing = getById(id);
        boolean codeChanged = !existing.getCode().equals(updated.getCode());
        if (codeChanged && disciplineRepository.existsByCode(updated.getCode())) {
            throw new BusinessException("Discipline code already exists");
        }
        existing.setCode(updated.getCode());
        existing.setName(updated.getName());
        existing.setWorkload(updated.getWorkload());
        existing.setSemester(updated.getSemester());
        return disciplineRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Discipline discipline = getById(id);
        disciplineRepository.delete(discipline);
    }
}
