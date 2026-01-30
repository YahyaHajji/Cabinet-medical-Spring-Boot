package com.cabinetmedical.controller.mvc;

import com.cabinetmedical.entity.Ordonnance;
import com.cabinetmedical.entity.Consultation;
import com.cabinetmedical.service.OrdonnanceService;
import com.cabinetmedical.service.ConsultationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Controller MVC pour la gestion des ordonnances médicales.
 * Gère les ordonnances liées aux consultations.
 * 
 */
@Controller
@RequestMapping("/ordonnances")
@RequiredArgsConstructor
public class OrdonnanceMvcController {

    private final OrdonnanceService ordonnanceService;
    private final ConsultationService consultationService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("ordonnances", ordonnanceService.findAll());
        return "ordonnance/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("ordonnance", new Ordonnance());
        model.addAttribute("consultations", consultationService.findAll());
        return "ordonnance/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Ordonnance ordonnance, RedirectAttributes redirectAttributes) {
        try {
            ordonnanceService.save(ordonnance);
            redirectAttributes.addFlashAttribute("successMessage", 
                ordonnance.getId() == null ? "Ordonnance créée avec succès" : "Ordonnance modifiée avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de l'enregistrement: " + e.getMessage());
        }
        return "redirect:/ordonnances";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            ordonnanceService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Ordonnance supprimée avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la suppression: " + e.getMessage());
        }
        return "redirect:/ordonnances";
    }
}
