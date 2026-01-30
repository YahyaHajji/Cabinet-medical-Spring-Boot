package com.cabinetmedical.controller;

import com.cabinetmedical.entity.Consultation;
import com.cabinetmedical.service.ConsultationService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consultations")
@RequiredArgsConstructor
public class ConsultationController {

    private final ConsultationService consultationService;

    @PostMapping
    public Consultation create(@RequestBody Consultation consultation) {
        return consultationService.save(consultation);
    }

    @GetMapping
    public List<Consultation> getAll() {
        return consultationService.findAll();
    }

    @GetMapping("/{id}")
    public Consultation getById(@PathVariable Long id) {
        return consultationService.findById(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        consultationService.delete(id);
    }
}
