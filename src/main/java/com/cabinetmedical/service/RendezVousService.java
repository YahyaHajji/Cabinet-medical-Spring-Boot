package com.cabinetmedical.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.cabinetmedical.entity.RendezVous;
import com.cabinetmedical.repository.RendezVousRepository;

/**
 * Service métier pour la gestion des rendez-vous.
 * Fournit les opérations CRUD et de filtrage par date.
 * 
 */
@Service
public class RendezVousService {

    private final RendezVousRepository repository;

	    public RendezVousService(RendezVousRepository repository) {
	        this.repository = repository;
	    }

    public List<RendezVous> findAll() {
        return repository.findAll();
    }

    public RendezVous findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new com.cabinetmedical.exception.EntityNotFoundException("Rendez-vous", id));
    }

    public RendezVous save(RendezVous rdv) {
        return repository.save(rdv);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public List<RendezVous> findByDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null && endDate == null) {
            return findAll();
        }
        return repository.findByDateRange(startDate, endDate);
    }
}
