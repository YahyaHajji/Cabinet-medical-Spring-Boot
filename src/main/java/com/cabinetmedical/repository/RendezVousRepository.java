package com.cabinetmedical.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cabinetmedical.entity.RendezVous;

@Repository
public interface RendezVousRepository extends JpaRepository<RendezVous, Long> {
    List<RendezVous> findByDate(LocalDate date);

    @org.springframework.data.jpa.repository.Query("""
        SELECT r FROM RendezVous r
        WHERE (:startDate IS NULL OR r.date >= :startDate)
          AND (:endDate IS NULL OR r.date <= :endDate)
        ORDER BY r.date
    """)
    List<RendezVous> findByDateRange(
        @org.springframework.lang.Nullable @org.springframework.data.repository.query.Param("startDate") LocalDate startDate,
        @org.springframework.lang.Nullable @org.springframework.data.repository.query.Param("endDate") LocalDate endDate
    );
}
