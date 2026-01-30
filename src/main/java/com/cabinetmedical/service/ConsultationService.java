package com.cabinetmedical.service;

import com.cabinetmedical.entity.Consultation;
import com.cabinetmedical.repository.ConsultationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service métier pour la gestion des consultations médicales.
 * Fournit les opérations CRUD pour les consultations.
 * 
 */
@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationRepository consultationRepository;

    public Consultation save(Consultation consultation) {
        return consultationRepository.save(consultation);
    }

    public List<Consultation> findAll() {
        return consultationRepository.findAll();
    }

    public Consultation findById(Long id) {
        return consultationRepository.findById(id)
                .orElseThrow(() -> new com.cabinetmedical.exception.EntityNotFoundException("Consultation", id));
    }

    public void delete(Long id) {
        consultationRepository.deleteById(id);
    }
}
