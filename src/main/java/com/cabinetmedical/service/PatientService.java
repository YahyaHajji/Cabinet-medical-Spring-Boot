package com.cabinetmedical.service;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cabinetmedical.entity.Patient;
import com.cabinetmedical.repository.PatientRepository;

/**
 * Service métier pour la gestion des patients.
 * Fournit les opérations CRUD et de recherche avec support de pagination.
 * 
 */
@Service
public class PatientService {
    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Transactional(readOnly = true)
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Page<Patient> getAllPatients(Pageable pageable) {
        return patientRepository.findAll(pageable);
    }

    public Patient save(Patient patient) {
        return patientRepository.save(patient);
    }

    public Patient getById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new com.cabinetmedical.exception.EntityNotFoundException("Patient", id));
    }

    public void delete(Long id) {
        patientRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Patient> searchByNom(String nom) {
        if (nom == null || nom.isBlank()) {
            return getAllPatients();
        }
        return patientRepository.findByNomContainingIgnoreCase(nom);
    }

    @Transactional(readOnly = true)
    public Page<Patient> searchByNom(String nom, Pageable pageable) {
        if (nom == null || nom.isBlank()) {
            return getAllPatients(pageable);
        }
        return patientRepository.findByNomContainingIgnoreCase(nom, pageable);
    }

}