package sn.isep.tprest.service; // Package des services

import org.springframework.security.crypto.password.PasswordEncoder; // Encodeur de mots de passe
import org.springframework.stereotype.Service; // Déclare un service
import sn.isep.tprest.dto.LoginRequest; // Requête de connexion
import sn.isep.tprest.dto.LoginResponse; // Réponse de connexion
import sn.isep.tprest.entity.User; // Entité
import sn.isep.tprest.exception.InvalidCredentialsException; // Exception 401
import sn.isep.tprest.repository.UserRepository; // Repository

@Service // Bean Spring
public class AuthService { // Règle métier de la connexion
    private final UserRepository userRepository; // Accès aux utilisateurs
    private final PasswordEncoder passwordEncoder; // Compare un mot de passe à un hachage BCrypt
    private final JwtService jwtService; // Génère le jeton

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) { // Injection
        this.userRepository = userRepository; // Mémorise le repository
        this.passwordEncoder = passwordEncoder; // Mémorise l'encodeur
        this.jwtService = jwtService; // Mémorise le service JWT
    } // Fin du constructeur

    public LoginResponse login(LoginRequest request) { // Authentifie et émet un JWT
        User user = userRepository.findByEmail(request.email()) // Email déjà normalisé par le DTO
                .orElseThrow(InvalidCredentialsException::new); // Email inconnu -> même 401 générique
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) { // Compare sans modifier le mot de passe reçu
            throw new InvalidCredentialsException(); // Mauvais mot de passe -> même 401 générique
        } // Fin du test
        return new LoginResponse(jwtService.generateToken(user.getId()), "Bearer", jwtService.getTtlSeconds()); // Jeton + type + durée
    } // Fin de login
} // Fin de la classe
