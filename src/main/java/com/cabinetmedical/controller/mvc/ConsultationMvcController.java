package com.cabinetmedical.controller.mvc;

import com.cabinetmedical.entity.Consultation;
import com.cabinetmedical.entity.Ordonnance;
import com.cabinetmedical.service.ConsultationService;
import com.cabinetmedical.repository.RendezVousRepository;
import com.cabinetmedical.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
@RequestMapping("/consultations")
@RequiredArgsConstructor
public class ConsultationMvcController {

    private final ConsultationService consultationService;
    private final RendezVousRepository rendezVousRepository;
    private final UserRepository userRepository;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("consultations", consultationService.findAll());
        return "consultation/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("consultation", new Consultation());
        model.addAttribute("appointments", rendezVousRepository.findAll());
        model.addAttribute("medecins", userRepository.findAll());
        return "consultation/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Consultation consultation, RedirectAttributes redirectAttributes, Model model) {
        model.addAttribute("appointments", rendezVousRepository.findAll());
        model.addAttribute("medecins", userRepository.findAll());
        try {
            // Cas : aucun rendez-vous sélectionné
            if (consultation.getRendezVous() != null &&
                consultation.getRendezVous().getId() == null) {
                consultation.setRendezVous(null);
            }

            consultationService.save(consultation);
            redirectAttributes.addFlashAttribute("successMessage", 
                consultation.getId() == null ? "Consultation créée avec succès" : "Consultation modifiée avec succès");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de l'enregistrement: " + e.getMessage());
        }
        return "redirect:/consultations";
    }
    
    @GetMapping("/{id}/ordonnances")
    public String ordonnancesByConsultation(@PathVariable Long id, Model model) {
        Consultation consultation = consultationService.findById(id);
        model.addAttribute("consultation", consultation);
        model.addAttribute("ordonnances", consultation.getOrdonnances());
        return "consultation/ordonnances";
    }

    @GetMapping("/{id}/ordonnances/add")
    public String addOrdonnanceFromConsultation(@PathVariable Long id, Model model) {

        Consultation consultation = consultationService.findById(id);

        Ordonnance ordonnance = new Ordonnance();
        ordonnance.setConsultation(consultation);

        model.addAttribute("ordonnance", ordonnance);
        model.addAttribute("consultation", consultation);

        return "ordonnance/form-from-consultation";
    }


}
