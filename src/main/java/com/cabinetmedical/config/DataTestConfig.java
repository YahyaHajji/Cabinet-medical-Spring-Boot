package com.cabinetmedical.config;

import com.cabinetmedical.entity.Patient;
import com.cabinetmedical.entity.RendezVous;
import com.cabinetmedical.entity.StatutRendezVous;
import com.cabinetmedical.entity.User;
import com.cabinetmedical.repository.PatientRepository;
import com.cabinetmedical.repository.RendezVousRepository;
import com.cabinetmedical.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Configuration for test data initialization.
 * Creates users with BCrypt passwords and sample data.
 * Follows Spring Boot 4.1 best practices.
 */

@Slf4j
@Configuration
@RequiredArgsConstructor
public class DataTestConfig {

    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initDatabase(
            UserRepository userRepository,
            PatientRepository patientRepository,
            RendezVousRepository rendezVousRepository) {
        return args -> {
            log.info("🔵 Initialisation des données de test...");
            
            try {
                // Create users with BCrypt passwords (create only missing ones)
                long userCount = userRepository.count();
                log.info("📊 Nombre d'utilisateurs existants: {}", userCount);
                
                int createdCount = 0;
                
                // Check and create admin
                if (userRepository.findByUsername("admin") == null) {
                    User admin = new User();
                    admin.setUsername("admin");
                    admin.setPassword(passwordEncoder.encode("admin123"));
                    admin.setRole("ADMIN");
                    userRepository.save(admin);
                    log.info("✅ Utilisateur créé: admin / admin123 (ADMIN)");
                    createdCount++;
                } else {
                    log.debug("ℹ️  Utilisateur 'admin' existe déjà");
                }

                // Check and create medecin
                if (userRepository.findByUsername("medecin") == null) {
                    User medecin = new User();
                    medecin.setUsername("medecin");
                    medecin.setPassword(passwordEncoder.encode("medecin123"));
                    medecin.setRole("MEDECIN");
                    userRepository.save(medecin);
                    log.info("✅ Utilisateur créé: medecin / medecin123 (MEDECIN)");
                    createdCount++;
                } else {
                    log.debug("ℹ️  Utilisateur 'medecin' existe déjà");
                }

                // Check and create secretaire
                if (userRepository.findByUsername("secretaire") == null) {
                    User secretaire = new User();
                    secretaire.setUsername("secretaire");
                    secretaire.setPassword(passwordEncoder.encode("secretaire123"));
                    secretaire.setRole("SECRETAIRE");
                    userRepository.save(secretaire);
                    log.info("✅ Utilisateur créé: secretaire / secretaire123 (SECRETAIRE)");
                    createdCount++;
                } else {
                    log.debug("ℹ️  Utilisateur 'secretaire' existe déjà");
                }
                
                if (createdCount > 0) {
                    log.info("✅ {} utilisateur(s) créé(s) avec succès! Total: {}", createdCount, userRepository.count());
                } else {
                    log.info("ℹ️  Tous les utilisateurs de test existent déjà ({}). Aucun utilisateur créé.", userRepository.count());
                }

                // Create sample patients
                long patientCount = patientRepository.count();
                log.info("📊 Nombre de patients existants: {}", patientCount);
                
                if (patientCount < 15) {
                    log.info("➕ Création des patients de test...");
                    
                    Patient[] patients = {
                        createPatient("Dupont", "Jean", "jean.dupont@example.com", "0123456789", LocalDate.of(1980, 5, 15)),
                        createPatient("Martin", "Marie", "marie.martin@example.com", "0987654321", LocalDate.of(1990, 8, 22)),
                        createPatient("Bernard", "Pierre", "pierre.bernard@example.com", "0147258369", LocalDate.of(1975, 3, 10)),
                        createPatient("Dubois", "Sophie", "sophie.dubois@example.com", "0258147369", LocalDate.of(1985, 11, 5)),
                        createPatient("Leroy", "Thomas", "thomas.leroy@example.com", "0369258147", LocalDate.of(1992, 7, 18)),
                        createPatient("Moreau", "Julie", "julie.moreau@example.com", "0472583691", LocalDate.of(1988, 2, 25)),
                        createPatient("Petit", "Lucas", "lucas.petit@example.com", "0583691472", LocalDate.of(1995, 9, 12)),
                        createPatient("Robert", "Emma", "emma.robert@example.com", "0691472583", LocalDate.of(1991, 4, 30)),
                        createPatient("Richard", "Antoine", "antoine.richard@example.com", "0714258369", LocalDate.of(1983, 6, 8)),
                        createPatient("Durand", "Camille", "camille.durand@example.com", "0825369147", LocalDate.of(1987, 12, 15)),
                        createPatient("Simon", "Léa", "lea.simon@example.com", "0936147258", LocalDate.of(1993, 1, 20)),
                        createPatient("Laurent", "Hugo", "hugo.laurent@example.com", "1047258369", LocalDate.of(1989, 10, 3)),
                        createPatient("Lefebvre", "Chloé", "chloe.lefebvre@example.com", "1158369147", LocalDate.of(1994, 5, 14)),
                        createPatient("Michel", "Nathan", "nathan.michel@example.com", "1269472583", LocalDate.of(1986, 8, 7)),
                        createPatient("Garcia", "Manon", "manon.garcia@example.com", "1372583691", LocalDate.of(1990, 11, 28))
                    };
                    
                    int created = 0;
                    for (Patient patient : patients) {
                        if (patientRepository.findByNomContainingIgnoreCase(patient.getNom()).stream()
                                .noneMatch(p -> p.getPrenom().equals(patient.getPrenom()))) {
                            patientRepository.save(patient);
                            log.info("✅ Patient créé: {} {}", patient.getPrenom(), patient.getNom());
                            created++;
                        }
                    }
                    
                    log.info("✅ {} patients créés avec succès! Total: {}", created, patientRepository.count());
                } else {
                    log.info("ℹ️  Suffisamment de patients existent déjà ({}). Aucun patient créé.", patientCount);
                }

                // Create sample rendez-vous
                long rdvCount = rendezVousRepository.count();
                log.info("📊 Nombre de rendez-vous existants: {}", rdvCount);
                
                if (rdvCount == 0 && patientRepository.count() > 0) {
                    log.info("➕ Création des rendez-vous de test...");
                    
                    var patients = patientRepository.findAll();
                    if (!patients.isEmpty()) {
                        RendezVous rdv1 = new RendezVous();
                        rdv1.setDate(LocalDate.now().plusDays(1));
                        rdv1.setHeure(LocalTime.of(10, 30));
                        rdv1.setStatut(StatutRendezVous.CONFIRME);
                        rdv1.setPatient(patients.get(0));
                        rendezVousRepository.save(rdv1);
                        log.info("✅ Rendez-vous créé: {} à {}h{}", rdv1.getDate(), rdv1.getHeure().getHour(), rdv1.getHeure().getMinute());

                        RendezVous rdv2 = new RendezVous();
                        rdv2.setDate(LocalDate.now().plusDays(2));
                        rdv2.setHeure(LocalTime.of(14, 0));
                        rdv2.setStatut(StatutRendezVous.EN_ATTENTE);
                        rdv2.setPatient(patients.size() > 1 ? patients.get(1) : patients.get(0));
                        rendezVousRepository.save(rdv2);
                        log.info("✅ Rendez-vous créé: {} à {}h{}", rdv2.getDate(), rdv2.getHeure().getHour(), rdv2.getHeure().getMinute());
                        
                        log.info("✅ {} rendez-vous créés avec succès!", rendezVousRepository.count());
                    } else {
                        log.warn("⚠️  Aucun patient disponible pour créer des rendez-vous");
                    }
                } else {
                    if (rdvCount > 0) {
                        log.info("ℹ️  Des rendez-vous existent déjà ({}). Aucun rendez-vous créé.", rdvCount);
                    } else {
                        log.warn("⚠️  Aucun patient disponible pour créer des rendez-vous");
                    }
                }
                
                log.info("✅ Initialisation des données de test terminée!");
                
            } catch (Exception e) {
                log.error("❌ Erreur lors de l'initialisation des données de test: {}", e.getMessage(), e);
                throw e;
            }
        };
    }

    private Patient createPatient(String nom, String prenom, String email, String telephone, LocalDate dateNaissance) {
        Patient patient = new Patient();
        patient.setNom(nom);
        patient.setPrenom(prenom);
        patient.setEmail(email);
        patient.setTelephone(telephone);
        patient.setDateNaissance(dateNaissance);
        return patient;
    }
}
