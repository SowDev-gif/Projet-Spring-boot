package sn.isep.tprest; // Package des tests

import static org.hamcrest.Matchers.containsString; // Contient une chaîne
import static org.junit.jupiter.api.Assertions.assertEquals; // Égalité
import static org.junit.jupiter.api.Assertions.assertTrue; // Vrai
import static org.springframework.http.MediaType.APPLICATION_JSON; // Type JSON
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete; // DELETE
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get; // GET
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post; // POST
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put; // PUT
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header; // En-têtes
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content; // Corps
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath; // JSON
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status; // Statut

import com.jayway.jsonpath.JsonPath; // Lecture JSON
import io.jsonwebtoken.Jwts; // Fabrique JWT
import io.jsonwebtoken.security.Keys; // Clés
import java.security.SecureRandom; // Aléa
import java.time.Instant; // Instant
import java.util.stream.Stream; // Flux
import org.junit.jupiter.api.BeforeEach; // Avant chaque test
import org.junit.jupiter.api.Test; // Test
import org.junit.jupiter.params.ParameterizedTest; // Test paramétré
import org.junit.jupiter.params.provider.MethodSource; // Source de données
import org.springframework.beans.factory.annotation.Autowired; // Injection
import org.springframework.security.crypto.password.PasswordEncoder; // Encodeur
import org.springframework.test.web.servlet.MockMvc; // Client HTTP simulé
import org.springframework.test.web.servlet.ResultActions; // Résultat
import sn.isep.tprest.entity.Role; // Rôles
import sn.isep.tprest.entity.User; // Entité
import sn.isep.tprest.repository.ProductRepository; // Repository
import sn.isep.tprest.repository.UserRepository; // Repository
import sn.isep.tprest.service.JwtService; // Service JWT

class ApiIT extends AbstractIT { // Scénarios d'intégration avec la vraie sécurité
    private static final String PWD = "MotDePasse#2026"; // Mot de passe fictif de test
    private static final String AUTH = "Authorization"; // En-tête
    @Autowired MockMvc mvc; // Client HTTP simulé
    @Autowired UserRepository users; // Repository utilisateurs
    @Autowired ProductRepository products; // Repository produits
    @Autowired PasswordEncoder encoder; // Encodeur
    @Autowired JwtService jwt; // Service JWT

    @BeforeEach // Base vide avant chaque test
    void clean() { products.deleteAll(); users.deleteAll(); } // Nettoyage

    private User insert(String email, String pwd, Role role) { // Insère un compte directement en base
        User u = new User(); // Nouvelle entité
        u.setName("Compte Test"); // Nom
        u.setEmail(email); // Email
        u.setPasswordHash(encoder.encode(pwd)); // Hachage BCrypt
        u.setRole(role); // Rôle
        return users.saveAndFlush(u); // Enregistre
    } // Fin de insert

    private String login(String email, String pwd) throws Exception { // Connecte et retourne le token
        String body = "{\"email\":\"" + email + "\",\"password\":\"" + pwd + "\"}"; // Corps JSON
        String json = mvc.perform(post("/api/auth/login").contentType(APPLICATION_JSON).content(body)) // Appel
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString(); // Attend 200
        return JsonPath.read(json, "$.accessToken"); // Extrait le token
    } // Fin de login

    private String adminToken() throws Exception { insert("admin@example.org", PWD, Role.ADMIN); return "Bearer " + login("admin@example.org", PWD); } // Token ADMIN
    private String userToken() throws Exception { insert("user@example.org", PWD, Role.USER); return "Bearer " + login("user@example.org", PWD); } // Token USER

    private ResultActions send(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder req, String token, String body) throws Exception { // Envoie une requête
        if (token != null) { req.header(AUTH, token); } // Ajoute le token
        if (body != null) { req.contentType(APPLICATION_JSON).content(body); } // Ajoute le corps
        return mvc.perform(req); // Exécute
    } // Fin de send

    // ---------- Inscription et connexion ----------

    @Test // Inscription publique
    void registerAssignsUserAndHidesSecrets() throws Exception { // Rôle USER, pas de secret
        send(post("/api/auth/register"), null, "{\"name\":\"Awa Diop\",\"email\":\" AWA@Example.org \",\"password\":\"" + PWD + "\"}") // Email à normaliser
                .andExpect(status().isCreated()).andExpect(header().exists("Location")) // 201 + Location
                .andExpect(jsonPath("$.role").value("USER")).andExpect(jsonPath("$.email").value("awa@example.org")) // USER + normalisé
                .andExpect(jsonPath("$.password").doesNotExist()).andExpect(jsonPath("$.passwordHash").doesNotExist()); // Aucun secret
        assertTrue(users.findByEmail("awa@example.org").orElseThrow().getPasswordHash().startsWith("$2")); // Haché en BCrypt
    } // Fin du test

    @Test // Rôle interdit à l'inscription
    void registerWithRoleIs400AndCreatesNothing() throws Exception { // 400 sans création
        send(post("/api/auth/register"), null, "{\"name\":\"Awa Diop\",\"email\":\"a@example.org\",\"password\":\"" + PWD + "\",\"role\":\"ADMIN\"}") // Avec role
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400)); // 400
        assertEquals(0, users.count()); // Rien créé
    } // Fin du test

    @Test // Conflit après normalisation
    void registerDuplicateAfterNormalizationIs409() throws Exception { // 409
        insert("awa@example.org", PWD, Role.USER); // Compte existant
        send(post("/api/auth/register"), null, "{\"name\":\"Autre Awa\",\"email\":\"AWA@EXAMPLE.ORG\",\"password\":\"" + PWD + "\"}") // Même email en majuscules
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409)); // 409
        assertEquals(1, users.count()); // Inchangé
    } // Fin du test

    @Test // Connexion : même message pour email inconnu et mauvais mot de passe
    void loginFailuresShareTheSameMessage() throws Exception { // 401 identiques
        insert("awa@example.org", PWD, Role.USER); // Compte
        String m1 = send(post("/api/auth/login"), null, "{\"email\":\"inconnu@example.org\",\"password\":\"" + PWD + "\"}") // Email inconnu
                .andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString(); // 401
        String m2 = send(post("/api/auth/login"), null, "{\"email\":\"awa@example.org\",\"password\":\"mauvais-mot-de-passe\"}") // Mauvais mot de passe
                .andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString(); // 401
        assertEquals((String) JsonPath.read(m1, "$.message"), JsonPath.read(m2, "$.message")); // Même message
    } // Fin du test

    @Test // Connexion réussie, sans session
    void loginSucceedsWithoutSessionCookie() throws Exception { // Format de la réponse
        insert("awa@example.org", PWD, Role.USER); // Compte
        send(post("/api/auth/login"), null, "{\"email\":\"AWA@example.org\",\"password\":\"" + PWD + "\"}") // Email normalisé
                .andExpect(status().isOk()).andExpect(jsonPath("$.tokenType").value("Bearer")) // Bearer
                .andExpect(jsonPath("$.expiresIn").value(900)).andExpect(header().doesNotExist("Set-Cookie")); // 900 s, aucun cookie de session
    } // Fin du test

    @Test // Corps mal formé
    void malformedLoginBodyIs400() throws Exception { // 400
        send(post("/api/auth/login"), null, "{pas du json").andExpect(status().isBadRequest()); // JSON illisible
        send(post("/api/auth/login"), null, "{\"email\":\"a@example.org\"}").andExpect(status().isBadRequest()); // Mot de passe manquant
    } // Fin du test

    // ---------- Tokens ----------

    @Test // Tokens refusés
    void invalidTokensAre401WithJson() throws Exception { // Absent, mal formé, expiré, non signé, autre clé
        User admin = insert("admin@example.org", PWD, Role.ADMIN); // Compte
        send(get("/api/products"), null, null).andExpect(status().isUnauthorized()).andExpect(jsonPath("$.status").value(401)); // Absent
        send(get("/api/products"), "Bearer n.importe.quoi", null).andExpect(status().isUnauthorized()); // Mal formé
        String expired = jwt.generateToken(admin.getId(), Instant.now().minusSeconds(3600), 900); // Expiré
        send(get("/api/products"), "Bearer " + expired, null).andExpect(status().isUnauthorized()); // Expiré
        String unsigned = Jwts.builder().subject(String.valueOf(admin.getId())).compact(); // Non signé
        send(get("/api/products"), "Bearer " + unsigned, null).andExpect(status().isUnauthorized()); // Non signé
        byte[] other = new byte[32]; new SecureRandom().nextBytes(other); // Autre clé
        String forged = Jwts.builder().subject(String.valueOf(admin.getId())).signWith(Keys.hmacShaKeyFor(other)).compact(); // Mauvaise signature
        send(get("/api/products"), "Bearer " + forged, null).andExpect(status().isUnauthorized()); // Refusé
    } // Fin du test

    // ---------- Produits ----------

    @Test // Parcours ADMIN complet
    void adminProductCrud() throws Exception { // CRUD
        String admin = adminToken(); // Token
        String created = send(post("/api/products"), admin, "{\"name\":\" Clavier \",\"description\":null,\"price\":12.30}") // Création
                .andExpect(status().isCreated()).andExpect(header().exists("Location")) // 201 + Location
                .andExpect(jsonPath("$.name").value("Clavier")).andExpect(jsonPath("$.price").value(12.3)) // Nom nettoyé
                .andReturn().getResponse().getContentAsString(); // Corps
        int id = JsonPath.read(created, "$.id"); // Identifiant
        send(get("/api/products"), admin, null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1)); // Liste
        send(get("/api/products/" + id), admin, null).andExpect(status().isOk()); // Détail
        send(put("/api/products/" + id), admin, "{\"name\":\"Souris\",\"price\":5}").andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Souris")); // Modification
        send(delete("/api/products/" + id), admin, null).andExpect(status().isNoContent()).andExpect(content().string("")); // 204 sans corps
        send(get("/api/products/" + id), admin, null).andExpect(status().isNotFound()); // 404 après suppression
        send(delete("/api/products/" + id), admin, null).andExpect(status().isNotFound()); // 404 seconde suppression
        send(put("/api/products/" + id), admin, "{\"name\":\"Souris\",\"price\":5}").andExpect(status().isNotFound()); // PUT ne crée pas
        send(get("/api/products/abc"), admin, null).andExpect(status().isBadRequest()); // Identifiant mal formé
        send(get("/api/products"), admin, null).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0)); // Liste vide -> []
    } // Fin du test

    @Test // USER : lecture oui, écriture 403
    void userCanReadButNotWriteProducts() throws Exception { // 403 sans changement
        String admin = adminToken(); // Token admin
        String created = send(post("/api/products"), admin, "{\"name\":\"Clavier\",\"price\":12.34}").andReturn().getResponse().getContentAsString(); // Produit existant
        int id = JsonPath.read(created, "$.id"); // Identifiant
        String user = userToken(); // Token user
        send(get("/api/products"), user, null).andExpect(status().isOk()); // Liste
        send(get("/api/products/" + id), user, null).andExpect(status().isOk()); // Détail
        send(post("/api/products"), user, "{\"name\":\"Souris\",\"price\":5}").andExpect(status().isForbidden()).andExpect(jsonPath("$.status").value(403)); // POST refusé
        send(put("/api/products/" + id), user, "{\"name\":\"Hack\",\"price\":1}").andExpect(status().isForbidden()); // PUT refusé
        send(delete("/api/products/" + id), user, null).andExpect(status().isForbidden()); // DELETE refusé
        assertEquals(1, products.count()); // Base inchangée
        assertEquals("Clavier", products.findAll().get(0).getName()); // Produit inchangé
    } // Fin du test

    static Stream<String> invalidProducts() { // Corps invalides attendus en 400
        return Stream.of( // Liste
                "{\"price\":5}", "{\"name\":null,\"price\":5}", "{\"name\":\"\",\"price\":5}", "{\"name\":\"   \",\"price\":5}", // Noms absents/vides
                "{\"name\":\"A\",\"price\":5}", "{\"name\":\"" + "a".repeat(101) + "\",\"price\":5}", // 1 et 101 caractères
                "{\"name\":\"  A  \",\"price\":5}", // 1 caractère après nettoyage
                "{\"name\":\"Clavier\",\"description\":\"" + "d".repeat(1001) + "\",\"price\":5}", // Description trop longue
                "{\"name\":\"Clavier\"}", "{\"name\":\"Clavier\",\"price\":null}", "{\"name\":\"Clavier\",\"price\":0}", // Prix absent/null/zéro
                "{\"name\":\"Clavier\",\"price\":-1}", "{\"name\":\"Clavier\",\"price\":1.234}", "{\"name\":\"Clavier\",\"price\":1.230}"); // Négatif, 3 décimales
    } // Fin de invalidProducts

    @ParameterizedTest // Un test par corps
    @MethodSource("invalidProducts") // Source
    void invalidProductIs400AndDatabaseUnchanged(String body) throws Exception { // 400
        String admin = adminToken(); // Token
        send(post("/api/products"), admin, body).andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400)); // POST refusé
        assertEquals(0, products.count()); // Rien créé
    } // Fin du test

    @Test // Valeurs valides et limites
    void validProductBoundaries() throws Exception { // 201
        String admin = adminToken(); // Token
        for (String price : new String[] {"0.01", "1", "12.34"}) { // Prix valides
            send(post("/api/products"), admin, "{\"name\":\"Ab\",\"description\":\"\",\"price\":" + price + "}").andExpect(status().isCreated()); // Créé
        } // Fin de la boucle
        send(post("/api/products"), admin, "{\"name\":\"" + "a".repeat(100) + "\",\"description\":\"" + "d".repeat(1000) + "\",\"price\":1}").andExpect(status().isCreated()); // Limites 100 et 1000
        assertEquals(4, products.count()); // Quatre produits
    } // Fin du test

    // ---------- Utilisateurs ----------

    @Test // USER ne peut pas gérer les utilisateurs
    void userCannotListUsers() throws Exception { // 403 même pour son propre compte
        String user = userToken(); // Token
        send(get("/api/users"), user, null).andExpect(status().isForbidden()); // Liste interdite
        send(get("/api/users/" + users.findByEmail("user@example.org").orElseThrow().getId()), user, null).andExpect(status().isForbidden()); // Son propre compte aussi
    } // Fin du test

    static Stream<String> invalidUsers() { // Corps invalides pour la création ADMIN
        String ok = "\"name\":\"Awa Diop\",\"email\":\"awa@example.org\",\"password\":\"MotDePasse#2026\",\"role\":\"USER\""; // Base valide
        return Stream.of( // Liste
                "{\"email\":\"a@example.org\",\"password\":\"MotDePasse#2026\",\"role\":\"USER\"}", // Nom absent
                "{\"name\":\"A\",\"email\":\"a@example.org\",\"password\":\"MotDePasse#2026\",\"role\":\"USER\"}", // Nom 1 caractère
                "{\"name\":\"Awa\",\"email\":\"pas-un-email\",\"password\":\"MotDePasse#2026\",\"role\":\"USER\"}", // Email invalide
                "{\"name\":\"Awa\",\"email\":\"" + "a".repeat(250) + "@b.sn\",\"password\":\"MotDePasse#2026\",\"role\":\"USER\"}", // Email 255 caractères
                "{\"name\":\"Awa\",\"email\":\"a@example.org\",\"role\":\"USER\"}", // Mot de passe absent
                "{\"name\":\"Awa\",\"email\":\"a@example.org\",\"password\":null,\"role\":\"USER\"}", // Mot de passe null
                "{\"name\":\"Awa\",\"email\":\"a@example.org\",\"password\":\"1234567\",\"role\":\"USER\"}", // 7 caractères
                "{\"name\":\"Awa\",\"email\":\"a@example.org\",\"password\":\"" + "a".repeat(73) + "\",\"role\":\"USER\"}", // 73 caractères
                "{\"name\":\"Awa\",\"email\":\"a@example.org\",\"password\":\"MotDePasse#2026\",\"role\":\"SUPERUSER\"}", // Rôle hors énumération
                "{\"name\":\"Awa\",\"email\":\"a@example.org\",\"password\":\"MotDePasse#2026\"}", // Rôle manquant
                "{" + ok.replace("Awa Diop", "   ") + "}"); // Nom d'espaces
    } // Fin de invalidUsers

    @ParameterizedTest // Un test par corps
    @MethodSource("invalidUsers") // Source
    void invalidUserIs400AndDatabaseUnchanged(String body) throws Exception { // 400
        String admin = adminToken(); // Token
        send(post("/api/users"), admin, body).andExpect(status().isBadRequest()); // Refusé
        assertEquals(1, users.count()); // Seul l'admin existe
    } // Fin du test

    @Test // Limites de mot de passe et conservation des espaces
    void adminCreatesUsersWithBoundaryPasswords() throws Exception { // 201 puis connexion
        String admin = adminToken(); // Token
        send(post("/api/users"), admin, "{\"name\":\"Awa\",\"email\":\"huit@example.org\",\"password\":\"12345678\",\"role\":\"USER\"}").andExpect(status().isCreated()); // 8 caractères
        send(post("/api/users"), admin, "{\"name\":\"Awa\",\"email\":\"max@example.org\",\"password\":\"" + "a".repeat(72) + "\",\"role\":\"ADMIN\"}").andExpect(status().isCreated()); // 72 caractères
        send(post("/api/users"), admin, "{\"name\":\"Awa\",\"email\":\"esp@example.org\",\"password\":\"  abc defg  \",\"role\":\"USER\"}").andExpect(status().isCreated()); // Espaces conservés
        send(post("/api/auth/login"), null, "{\"email\":\"esp@example.org\",\"password\":\"  abc defg  \"}").andExpect(status().isOk()); // Connexion avec espaces exacts
        send(post("/api/auth/login"), null, "{\"email\":\"esp@example.org\",\"password\":\"abc defg\"}").andExpect(status().isUnauthorized()); // Sans espaces : refusé
    } // Fin du test

    @Test // Modification : mot de passe omis, changé, invalide
    void updateUserPasswordRules() throws Exception { // Hachage conservé ou remplacé
        String admin = adminToken(); // Token
        User target = insert("cible@example.org", PWD, Role.USER); // Compte cible
        String before = target.getPasswordHash(); // Hachage initial
        String base = "\"name\":\"Cible\",\"email\":\"cible@example.org\",\"role\":\"USER\""; // Corps de base (garde son propre email)
        send(put("/api/users/" + target.getId()), admin, "{" + base + "}").andExpect(status().isOk()); // Password omis
        assertEquals(before, users.findById(target.getId()).orElseThrow().getPasswordHash()); // Hachage conservé
        send(put("/api/users/" + target.getId()), admin, "{" + base + ",\"password\":null}").andExpect(status().isBadRequest()); // null fourni
        send(put("/api/users/" + target.getId()), admin, "{" + base + ",\"password\":\"court\"}").andExpect(status().isBadRequest()); // Invalide
        assertEquals(before, users.findById(target.getId()).orElseThrow().getPasswordHash()); // Inchangé
        send(put("/api/users/" + target.getId()), admin, "{" + base + ",\"password\":\"NouveauMotDePasse#1\"}").andExpect(status().isOk()); // Changement
        send(post("/api/auth/login"), null, "{\"email\":\"cible@example.org\",\"password\":\"NouveauMotDePasse#1\"}").andExpect(status().isOk()); // Nouvelle valeur acceptée
        send(post("/api/auth/login"), null, "{\"email\":\"cible@example.org\",\"password\":\"" + PWD + "\"}").andExpect(status().isUnauthorized()); // Ancienne refusée
    } // Fin du test

    @Test // Modification : conflits d'email et ressource absente
    void updateUserConflictsAndNotFound() throws Exception { // 409 et 404
        String admin = adminToken(); // Token
        insert("pris@example.org", PWD, Role.USER); // Email déjà pris
        User target = insert("cible@example.org", PWD, Role.USER); // Cible
        send(put("/api/users/" + target.getId()), admin, "{\"name\":\"Cible\",\"email\":\" PRIS@Example.org \",\"role\":\"USER\"}").andExpect(status().isConflict()); // 409 après normalisation
        send(post("/api/users"), admin, "{\"name\":\"Awa\",\"email\":\"PRIS@example.org\",\"password\":\"" + PWD + "\",\"role\":\"USER\"}").andExpect(status().isConflict()); // 409 à la création
        send(put("/api/users/999999"), admin, "{\"name\":\"Cible\",\"email\":\"x@example.org\",\"role\":\"USER\"}").andExpect(status().isNotFound()); // 404
        send(put("/api/users/" + target.getId()), admin, "{\"name\":\"Cible\",\"email\":\"cible@example.org\",\"role\":\"INCONNU\"}").andExpect(status().isBadRequest()); // Rôle inconnu
        assertEquals("cible@example.org", users.findById(target.getId()).orElseThrow().getEmail()); // Inchangé
    } // Fin du test

    @Test // Rétrogradation et suppression avec un token déjà émis
    void demotionAndDeletionApplyToIssuedTokens() throws Exception { // 403 puis 401
        User a = insert("a@example.org", PWD, Role.ADMIN); // Premier admin
        insert("b@example.org", PWD, Role.ADMIN); // Second admin
        String ta = "Bearer " + login("a@example.org", PWD); // Token de A
        String tb = "Bearer " + login("b@example.org", PWD); // Token de B
        send(get("/api/users"), ta, null).andExpect(status().isOk()); // A est admin
        send(put("/api/users/" + a.getId()), tb, "{\"name\":\"Ancien Admin\",\"email\":\"a@example.org\",\"role\":\"USER\"}").andExpect(status().isOk()); // B rétrograde A
        send(get("/api/users"), ta, null).andExpect(status().isForbidden()); // Droits perdus dès la requête suivante
        send(delete("/api/users/" + a.getId()), tb, null).andExpect(status().isNoContent()); // B supprime A
        send(get("/api/products"), ta, null).andExpect(status().isUnauthorized()); // Compte supprimé -> 401
    } // Fin du test

    // ---------- Documentation ----------

    @Test // Swagger public
    void documentationIsPublicAndDeclaresBearerAuth() throws Exception { // Accès sans token
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk()) // Public
                .andExpect(content().string(containsString("bearerAuth"))); // Schéma de sécurité déclaré
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk()); // Interface publique
        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection()); // Redirection autorisée
    } // Fin du test
} // Fin de la classe
