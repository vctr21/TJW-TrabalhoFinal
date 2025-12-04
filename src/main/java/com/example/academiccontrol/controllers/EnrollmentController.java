package com.example.academiccontrol.controllers;

import com.example.academiccontrol.config.exception.BusinessException;
import com.example.academiccontrol.entities.Enrollment;
import com.example.academiccontrol.entities.EnrollmentStatus;
import com.example.academiccontrol.services.DisciplineService;
import com.example.academiccontrol.services.EnrollmentService;
import com.example.academiccontrol.services.StudentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final StudentService studentService;
    private final DisciplineService disciplineService;

    public EnrollmentController(
            EnrollmentService enrollmentService,
            StudentService studentService,
            DisciplineService disciplineService) {
        this.enrollmentService = enrollmentService;
        this.studentService = studentService;
        this.disciplineService = disciplineService;
    }

    @GetMapping("/enrollments")
    public String list(Model model) {
        model.addAttribute("enrollments", enrollmentService.findAll());
        return "enrollments/list";
    }

    @GetMapping("/enrollments/new")
    public String newEnrollment(Model model) {
        Enrollment enrollment = new Enrollment();
        enrollment.setEnrollmentDate(java.time.LocalDate.now());
        model.addAttribute("enrollment", enrollment);
        populateReferenceData(model);
        return "enrollments/form";
    }

    @PostMapping("/enrollments")
    public String create(
            @RequestParam("studentId") Long studentId,
            @RequestParam("disciplineId") Long disciplineId,
            @Valid @ModelAttribute("enrollment") Enrollment enrollment,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateReferenceData(model);
            model.addAttribute("selectedStudentId", studentId);
            model.addAttribute("selectedDisciplineId", disciplineId);
            return "enrollments/form";
        }
        try {
            enrollmentService.create(studentId, disciplineId, enrollment);
            redirectAttributes.addFlashAttribute("successMessage", "Enrollment created successfully");
            return "redirect:/enrollments";
        } catch (BusinessException ex) {
            bindingResult.rejectValue("student", "error.student", ex.getMessage());
            populateReferenceData(model);
            model.addAttribute("selectedStudentId", studentId);
            model.addAttribute("selectedDisciplineId", disciplineId);
            return "enrollments/form";
        }
    }

    @GetMapping("/enrollments/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        Enrollment enrollment = enrollmentService.getById(id);
        model.addAttribute("enrollment", enrollment);
        populateReferenceData(model);
        model.addAttribute("selectedStudentId", enrollment.getStudent().getId());
        model.addAttribute("selectedDisciplineId", enrollment.getDiscipline().getId());
        return "enrollments/form";
    }

    @PostMapping("/enrollments/{id}")
    public String update(
            @PathVariable Long id,
            @RequestParam("studentId") Long studentId,
            @RequestParam("disciplineId") Long disciplineId,
            @Valid @ModelAttribute("enrollment") Enrollment enrollment,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            populateReferenceData(model);
            model.addAttribute("selectedStudentId", studentId);
            model.addAttribute("selectedDisciplineId", disciplineId);
            return "enrollments/form";
        }
        try {
            enrollmentService.update(id, studentId, disciplineId, enrollment);
            redirectAttributes.addFlashAttribute("successMessage", "Enrollment updated successfully");
            return "redirect:/enrollments";
        } catch (BusinessException ex) {
            bindingResult.rejectValue("student", "error.student", ex.getMessage());
            populateReferenceData(model);
            model.addAttribute("selectedStudentId", studentId);
            model.addAttribute("selectedDisciplineId", disciplineId);
            return "enrollments/form";
        }
    }

    @PostMapping("/enrollments/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        enrollmentService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Enrollment deleted");
        return "redirect:/enrollments";
    }

    private void populateReferenceData(Model model) {
        model.addAttribute("students", studentService.findAll());
        model.addAttribute("disciplines", disciplineService.findAll());
        model.addAttribute("statuses", EnrollmentStatus.values());
    }
}
