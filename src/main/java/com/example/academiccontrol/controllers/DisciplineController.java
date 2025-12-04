package com.example.academiccontrol.controllers;

import com.example.academiccontrol.config.exception.BusinessException;
import com.example.academiccontrol.entities.Discipline;
import com.example.academiccontrol.services.DisciplineService;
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
public class DisciplineController {

    private final DisciplineService disciplineService;

    public DisciplineController(DisciplineService disciplineService) {
        this.disciplineService = disciplineService;
    }

    @GetMapping("/disciplines")
    public String list(Model model) {
        model.addAttribute("disciplines", disciplineService.findAll());
        return "disciplines/list";
    }

    @GetMapping("/disciplines/new")
    public String newDiscipline(Model model) {
        model.addAttribute("discipline", new Discipline());
        return "disciplines/form";
    }

    @PostMapping("/disciplines")
    public String create(
            @Valid @ModelAttribute("discipline") Discipline discipline,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "disciplines/form";
        }
        try {
            disciplineService.create(discipline);
            redirectAttributes.addFlashAttribute("successMessage", "Discipline created successfully");
            return "redirect:/disciplines";
        } catch (BusinessException ex) {
            bindingResult.rejectValue("code", "error.code", ex.getMessage());
            return "disciplines/form";
        }
    }

    @GetMapping("/disciplines/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        model.addAttribute("discipline", disciplineService.getById(id));
        return "disciplines/form";
    }

    @PostMapping("/disciplines/{id}")
    public String update(
            @PathVariable Long id,
            @Valid @ModelAttribute("discipline") Discipline discipline,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "disciplines/form";
        }
        try {
            disciplineService.update(id, discipline);
            redirectAttributes.addFlashAttribute("successMessage", "Discipline updated successfully");
            return "redirect:/disciplines";
        } catch (BusinessException ex) {
            bindingResult.rejectValue("code", "error.code", ex.getMessage());
            return "disciplines/form";
        }
    }

    @PostMapping("/disciplines/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        disciplineService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Discipline deleted");
        return "redirect:/disciplines";
    }
}
