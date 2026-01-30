package com.cabinetmedical.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.cabinetmedical.entity.Patient;
import com.cabinetmedical.service.PatientService;


@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public String listPatients(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("nom").ascending());
        
        if (search != null && !search.isBlank()) {
            // Paginated search
            Page<Patient> patientPage = patientService.searchByNom(search, pageable);
            model.addAttribute("patients", patientPage.getContent());
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", patientPage.getTotalPages());
            model.addAttribute("totalItems", patientPage.getTotalElements());
            model.addAttribute("pageSize", size);
            model.addAttribute("search", search);
            model.addAttribute("isSearch", true);
        } else {
            // Pagination for all patients
            Page<Patient> patientPage = patientService.getAllPatients(pageable);
            model.addAttribute("patients", patientPage.getContent());
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", patientPage.getTotalPages());
            model.addAttribute("totalItems", patientPage.getTotalElements());
            model.addAttribute("pageSize", size);
            model.addAttribute("isSearch", false);
        }
        return "patients/list";
    }

    @GetMapping("/new")
    public String newPatient(Model model) {
        model.addAttribute("patient", new Patient());
        return "patients/form";
    }

    @GetMapping("/edit/{id}")
    public String editPatient(@PathVariable Long id, Model model) {
        model.addAttribute("patient", patientService.getById(id));
        return "patients/form";
    }

    @PostMapping("/save")
    public String savePatient(
            @Validated @ModelAttribute Patient patient,
            BindingResult result,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "patients/form";
        }
        try {
            patientService.save(patient);
            redirectAttributes.addFlashAttribute("successMessage", 
                patient.getId() == null ? "Patient créé avec succès" : "Patient modifié avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de l'enregistrement: " + e.getMessage());
        }
        return "redirect:/patients";
    }

    @GetMapping("/delete/{id}")
    public String deletePatient(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        patientService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", "Patient supprimé avec succès");
        return "redirect:/patients";
    }

}