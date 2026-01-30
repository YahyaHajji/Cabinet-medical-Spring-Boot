package com.cabinetmedical.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime dateConsultation;

    @Column(length = 1000)
    private String diagnostic;

    @Column(length = 2000)
    private String notes;

    @OneToOne(optional = true)
    @JoinColumn(name = "rendez_vous_id", nullable = true)
    private RendezVous rendezVous;


    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "medecin_id", nullable = false)
    private User medecin;


    @OneToMany(mappedBy = "consultation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Ordonnance> ordonnances;
}
