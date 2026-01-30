package com.cabinetmedical.service;

import com.cabinetmedical.entity.Ordonnance;
import com.cabinetmedical.repository.OrdonnanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service métier pour la gestion des ordonnances médicales.
 * Fournit les opérations CRUD avec validation métier.
 * 
 * Validation: Une ordonnance doit être liée à une consultation
 */
@Service
@RequiredArgsConstructor
public class OrdonnanceService {

    private final OrdonnanceRepository ordonnanceRepository;

    public Ordonnance save(Ordonnance ordonnance) {
        if (ordonnance.getConsultation() == null) {
            throw new IllegalArgumentException("Une ordonnance doit être liée à une consultation");
        }
        return ordonnanceRepository.save(ordonnance);
    }


    public List<Ordonnance> findAll() {
        return ordonnanceRepository.findAll();
    }

    public void delete(Long id) {
        ordonnanceRepository.deleteById(id);
    }
}
