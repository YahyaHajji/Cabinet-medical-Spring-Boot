package com.cabinetmedical.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cabinetmedical.entity.RendezVous;
import com.cabinetmedical.entity.StatutRendezVous;
import com.cabinetmedical.service.PatientService;
import com.cabinetmedical.service.RendezVousService;

/**
 * Controller MVC pour la gestion des rendez-vous.
 * Fournit les endpoints CRUD pour les rendez-vous avec support de filtrage par date.
 * 
 */
@Controller
@RequestMapping("/rendezvous")
public class RendezVousController {

    private final RendezVousService rdvService;
    private final PatientService patientService;

    public RendezVousController(RendezVousService rdvService, PatientService patientService) {
        this.rdvService = rdvService;
        this.patientService = patientService;
    }

    // READ (LIST)
    @GetMapping
    public String list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            Model model) {
        var rdvs = rdvService.findByDateRange(startDate, endDate);
        model.addAttribute("rdvs", rdvs);
        model.addAttribute("filterStartDate", startDate);
        model.addAttribute("filterEndDate", endDate);
        return "rendezvous/list";
    }

    // CREATE (FORM)
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("rdv", new RendezVous());
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("statuts", StatutRendezVous.values());
        return "rendezvous/form";
    }

    // UPDATE (FORM)
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("rdv", rdvService.findById(id));
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("statuts", StatutRendezVous.values());
        return "rendezvous/form";
    }

    // CREATE + UPDATE
    @PostMapping("/save")
    public String save(@ModelAttribute RendezVous rdv, RedirectAttributes redirectAttributes) {
        try {
            rdvService.save(rdv);
            redirectAttributes.addFlashAttribute("successMessage", 
                rdv.getId() == null ? "Rendez-vous créé avec succès" : "Rendez-vous modifié avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de l'enregistrement: " + e.getMessage());
        }
        return "redirect:/rendezvous";
    }

    // DELETE
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        rdvService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Rendez-vous supprimé avec succès");
        return "redirect:/rendezvous";
    }
}
