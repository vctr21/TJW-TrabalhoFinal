package com.example.academiccontrol.controllers;

import com.example.academiccontrol.config.exception.BusinessException;
import com.example.academiccontrol.entities.Student;
import com.example.academiccontrol.entities.StudentStatus;
import com.example.academiccontrol.services.StudentService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/students")
    public String listStudents(Model model) {
        model.addAttribute("students", studentService.findAll());
        return "students/list";
    }

    @GetMapping("/students/new")
    public String newStudent(Model model) {
        model.addAttribute("student", new Student());
        model.addAttribute("statuses", StudentStatus.values());
        return "students/form";
    }

    @PostMapping("/students")
    public String createStudent(
            @Valid @ModelAttribute("student") Student student,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", StudentStatus.values());
            return "students/form";
        }
        try {
            studentService.create(student);
            redirectAttributes.addFlashAttribute("successMessage", "Student created successfully");
            return "redirect:/students";
        } catch (BusinessException ex) {
            bindingResult.rejectValue("registration", "error.registration", ex.getMessage());
            model.addAttribute("statuses", StudentStatus.values());
            return "students/form";
        }
    }

    @GetMapping("/students/{id}/edit")
    public String editStudent(@PathVariable Long id, Model model) {
        model.addAttribute("student", studentService.getById(id));
        model.addAttribute("statuses", StudentStatus.values());
        return "students/form";
    }

    @PostMapping("/students/{id}")
    public String updateStudent(
            @PathVariable Long id,
            @Valid @ModelAttribute("student") Student student,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("statuses", StudentStatus.values());
            return "students/form";
        }
        try {
            studentService.update(id, student);
            redirectAttributes.addFlashAttribute("successMessage", "Student updated successfully");
            return "redirect:/students";
        } catch (BusinessException ex) {
            bindingResult.rejectValue("registration", "error.registration", ex.getMessage());
            model.addAttribute("statuses", StudentStatus.values());
            return "students/form";
        }
    }

    @PostMapping("/students/{id}/delete")
    public String deleteStudent(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        studentService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Student deleted");
        return "redirect:/students";
    }
}
