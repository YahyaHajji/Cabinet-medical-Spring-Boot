package com.cabinetmedical.security;

import com.cabinetmedical.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Cette classe permet à Spring Security de charger les utilisateurs depuis la base de données en implémentant UserDetailsService.
 *  Elle récupère l’utilisateur via le repository, gère le cas d’absence, puis adapte l’entité User en UserDetails afin de permettre
 *  l’authentification et la gestion des rôles.
 * Follows Spring Boot 4.1 best practices with constructor injection.
 */
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var user = userRepository.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("Utilisateur non trouvé: " + username);
        }
        return new UserDetailsAdapter(user);
    }
}

