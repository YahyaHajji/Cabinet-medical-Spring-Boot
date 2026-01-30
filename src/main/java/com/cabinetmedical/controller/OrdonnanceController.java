package com.cabinetmedical.controller;

import com.cabinetmedical.entity.Ordonnance;
import com.cabinetmedical.service.OrdonnanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordonnances")
@RequiredArgsConstructor
public class OrdonnanceController {

    private final OrdonnanceService ordonnanceService;

    @PostMapping
    public Ordonnance create(@RequestBody Ordonnance ordonnance) {
        return ordonnanceService.save(ordonnance);
    }

    @GetMapping
    public List<Ordonnance> getAll() {
        return ordonnanceService.findAll();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        ordonnanceService.delete(id);
    }
}
