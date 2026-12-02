package sn.isep.tprest.security; // Package de sécurité

import org.springframework.context.annotation.Bean; // Déclare un bean
import org.springframework.context.annotation.Configuration; // Classe de configuration
import org.springframework.http.HttpMethod; // Méthodes HTTP
import org.springframework.security.config.annotation.web.builders.HttpSecurity; // Configuration HTTP
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity; // Active la sécurité web
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer; // Pour désactiver des modules
import org.springframework.security.config.http.SessionCreationPolicy; // Politique de session
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // BCrypt
import org.springframework.security.crypto.password.PasswordEncoder; // Interface
import org.springframework.security.web.SecurityFilterChain; // Chaîne de filtres
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter; // Point d'insertion du filtre JWT
import sn.isep.tprest.repository.UserRepository; // Repository
import sn.isep.tprest.service.JwtService; // Service JWT

@Configuration // Classe de configuration
@EnableWebSecurity // Active Spring Security
public class SecurityConfig { // Règles d'accès de l'API

    @Bean // Encodeur partagé
    public PasswordEncoder passwordEncoder() { // BCrypt avec sel intégré
        return new BCryptPasswordEncoder(); // Hachage lent adapté aux mots de passe
    } // Fin de passwordEncoder

    @Bean // Chaîne de sécurité
    public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService, UserRepository userRepository, // Dépendances
                                           RestAuthenticationEntryPoint entryPoint, RestAccessDeniedHandler deniedHandler) throws Exception { // Gestionnaires JSON
        http.csrf(AbstractHttpConfigurer::disable) // CSRF off : jeton uniquement par en-tête, aucun cookie d'authentification
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Aucune session serveur
                .formLogin(AbstractHttpConfigurer::disable) // Pas de formulaire de connexion
                .httpBasic(AbstractHttpConfigurer::disable) // Pas de HTTP Basic
                .logout(AbstractHttpConfigurer::disable) // Pas de déconnexion serveur
                .requestCache(AbstractHttpConfigurer::disable) // Pas de cache de requête (lié à la session)
                .exceptionHandling(e -> e.authenticationEntryPoint(entryPoint).accessDeniedHandler(deniedHandler)) // 401 et 403 en JSON
                .authorizeHttpRequests(auth -> auth // Règles d'autorisation
                        .requestMatchers(HttpMethod.POST, "/api/auth/register", "/api/auth/login").permitAll() // Inscription et connexion publiques
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**", "/v3/api-docs.yaml").permitAll() // Documentation publique
                        .requestMatchers("/error").permitAll() // Page d'erreur interne (JSON, sans détail)
                        .requestMatchers(HttpMethod.GET, "/api/products", "/api/products/**").hasAnyRole("USER", "ADMIN") // Lecture des produits
                        .requestMatchers("/api/products", "/api/products/**").hasRole("ADMIN") // Écriture des produits : ADMIN
                        .requestMatchers("/api/users", "/api/users/**").hasRole("ADMIN") // Tous les utilisateurs : ADMIN
                        .anyRequest().authenticated()) // Tout le reste exige une authentification
                .addFilterBefore(new JwtAuthenticationFilter(jwtService, userRepository), UsernamePasswordAuthenticationFilter.class); // Filtre JWT
        return http.build(); // Construit la chaîne
    } // Fin de filterChain
} // Fin de la classe
