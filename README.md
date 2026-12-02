# TP API REST sécurisée — Spring Boot, PostgreSQL, JWT, Swagger

API JSON de gestion de **produits** et d'**utilisateurs** avec authentification par email/mot de passe, jeton JWT (HS256) et rôles `USER` / `ADMIN`.

## 1. Versions utilisées

| Composant | Version |
|---|---|
| Java (JDK) | 21 |
| Spring Boot | 3.3.5 |
| Maven | 3.9+ |
| Spring Web | géré par Spring Boot 3.3.5 |
| Sécurité | Spring Security 6.3 (géré par Spring Boot) |
| JPA | Spring Data JPA / Hibernate 6.5 (géré par Spring Boot) |
| PostgreSQL | serveur 14+ ; pilote JDBC géré par Spring Boot |
| JWT | jjwt 0.12.6 |
| Documentation (Swagger) | springdoc-openapi 2.6.0 |

Vérifier le JDK utilisé par Maven : `mvn -v` (la ligne `Java version` doit afficher 21).

## 2. Préparer PostgreSQL

Avec le compte d'administration PostgreSQL, éditez d'abord `scripts/create-database.sql` pour remplacer `<mot_de_passe_local_a_definir>` par un mot de passe local, puis :

```bash
psql -U postgres -f scripts/create-database.sql
```

Le script crée : le rôle `tp_api` (`LOGIN`, `NOSUPERUSER`, `NOCREATEDB`, `NOCREATEROLE`), les bases `tp_rest` (démonstration) et `tp_rest_test` (tests) dont `tp_api` est propriétaire, et les droits `USAGE, CREATE` sur le schéma `public`. L'application se connecte **toujours** avec `tp_api`.

## 3. Variables d'environnement

| Variable | Exemple documentaire | Usage |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/tp_rest` | URL JDBC |
| `DB_USERNAME` | `tp_api` | Identifiant PostgreSQL |
| `DB_PASSWORD` | `<mot_de_passe_local_a_definir>` | Secret PostgreSQL |
| `JWT_SECRET_BASE64` | `<cle_base64_generee_localement>` | Clé de signature JWT |
| `JWT_TTL_SECONDS` | `900` | Validité de 15 minutes |
| `SPRING_PROFILES_ACTIVE` | `tp` | Profil d'exécution |

Aucun mot de passe ni clé de secours n'est codé en dur : si une variable manque, l'application **refuse de démarrer**.

### Générer la clé JWT (au moins 32 octets aléatoires, encodés en Base64)

```bash
openssl rand -base64 32
# Vérification de la taille après décodage : doit afficher 32 (ou plus)
echo -n "$JWT_SECRET_BASE64" | base64 -d | wc -c
```
Une phrase ou 32 caractères choisis à la main ne conviennent pas. L'application vérifie la taille décodée au démarrage.

### Définir les variables

Copiez `.env.example` en `.env` (ignoré par Git) et remplacez les marqueurs. **Spring Boot ne lit pas `.env` automatiquement** : chargez-le dans le terminal avant de démarrer.

```bash
# Linux / WSL / macOS
set -a; source .env; set +a
```
```powershell
# PowerShell
Get-Content .env | Where-Object { $_ -match '^[^#].*=' } | ForEach-Object { $k,$v = $_ -split '=',2; [Environment]::SetEnvironmentVariable($k,$v,'Process') }
```

## 4. Démarrer

```bash
mvn spring-boot:run
```
Avec `SPRING_PROFILES_ACTIVE=tp`, l'application démarre sur `http://localhost:8080`.

**Vérification de l'étape I** : sans variables ni profil, `mvn spring-boot:run` compile puis échoue (aucune base configurée) : c'est attendu.

**Vérification de l'étape II** : ajoutez temporairement une entité `@Entity class Test { @Id Long id; }`, démarrez, vérifiez avec `psql -U tp_api -d tp_rest -c "\dt"` que la table existe, puis supprimez l'entité et la table (`DROP TABLE test;`).

### Pourquoi `ddl-auto=update` ?
Dans le profil `tp`, `spring.jpa.hibernate.ddl-auto=update` crée les tables manquantes et ajoute les colonnes manquantes **sans supprimer** les données existantes : elles survivent aux redémarrages. `create` et `create-drop` suppriment le schéma au démarrage (ou à l'arrêt) et donc les données. `update` ne remplace pas de vraies migrations et ne corrige pas toujours les contraintes déjà présentes : après un premier démarrage, exécutez le complément reproductible :

```bash
psql -U tp_api -d tp_rest -f scripts/schema-complement.sql
```
Hors profil `tp`, `ddl-auto` vaut `none`.

## 5. Premier ADMIN (profil `bootstrap`)

Le profil `bootstrap` est **désactivé par défaut** et s'active localement en plus de `tp`, avec **une seule instance** :

```bash
export BOOTSTRAP_ADMIN_NAME="Admin Demo"
export BOOTSTRAP_ADMIN_EMAIL="admin@example.org"
export BOOTSTRAP_ADMIN_PASSWORD="<mot_de_passe_local_a_definir>"   # à choisir localement
SPRING_PROFILES_ACTIVE=tp,bootstrap mvn spring-boot:run
```
Règles : mêmes validations et même hachage BCrypt que les autres créations ; le compte n'est créé que si **aucun ADMIN n'existe** ; si un ADMIN existe, aucun compte n'est modifié ; si l'email est déjà pris par un autre compte, l'initialisation s'arrête avec un message explicite sans promouvoir ni modifier ce compte.

**Après réussite** : arrêtez l'application, supprimez le profil `bootstrap` et les variables `BOOTSTRAP_ADMIN_*` (`unset BOOTSTRAP_ADMIN_NAME BOOTSTRAP_ADMIN_EMAIL BOOTSTRAP_ADMIN_PASSWORD`), puis redémarrez avec `SPRING_PROFILES_ACTIVE=tp` seul.

### Créer un USER de test
Par l'inscription publique (Swagger UI ou curl), avec un email fictif et un mot de passe défini localement :
```bash
curl -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" \
  -d '{"name":"Awa Diop","email":"awa.diop@example.org","password":"<mot_de_passe_local_a_definir>"}'
```
Le serveur attribue toujours `USER`. Un champ `role` dans cette requête provoque un `400`.

## 6. Swagger UI

URL : <http://localhost:8080/swagger-ui/index.html> (ou `/swagger-ui.html`, qui redirige) — à adapter au port/contexte. Le document OpenAPI est sur `/v3/api-docs`. Ces ressources sont publiques ; les routes métier gardent leurs règles d'accès.

### URI de l'API

| Méthode | Chemin | Fonction | Accès | Succès |
|---|---|---|---|---|
| POST | `/api/auth/register` | Inscrire un compte USER | Public | 201 |
| POST | `/api/auth/login` | Authentifier et émettre un JWT | Public | 200 |
| GET | `/api/products` | Lister les produits | USER ou ADMIN | 200 |
| GET | `/api/products/{id}` | Consulter un produit | USER ou ADMIN | 200 |
| POST | `/api/products` | Créer un produit | ADMIN | 201 |
| PUT | `/api/products/{id}` | Modifier un produit | ADMIN | 200 |
| DELETE | `/api/products/{id}` | Supprimer un produit | ADMIN | 204 |
| GET | `/api/users` | Lister les utilisateurs | ADMIN | 200 |
| GET | `/api/users/{id}` | Consulter un utilisateur | ADMIN | 200 |
| POST | `/api/users` | Créer un utilisateur et son rôle | ADMIN | 201 |
| PUT | `/api/users/{id}` | Modifier un utilisateur | ADMIN | 200 |
| DELETE | `/api/users/{id}` | Supprimer un utilisateur | ADMIN | 204 |

### Parcours de démonstration (10 min)
1. Ouvrir Swagger UI sans token ; `POST /api/auth/register` : le rôle retourné est `USER`.
2. `POST /api/auth/login` avec ce compte ; copier `accessToken`.
3. **Authorize** : coller le JWT **seul** (sans guillemets ni `Bearer`, Swagger l'ajoute) ; valider ; fermer.
4. `GET /api/products` (200), puis `POST /api/products` et `GET /api/users` : **403**.
5. Retirer l'autorisation, se connecter en ADMIN, remplacer le token ; créer, consulter, modifier, supprimer un produit, puis les mêmes opérations sur un utilisateur.
6. Retirer l'autorisation : `GET /api/products` → **401**. Avec un compte autorisé : montrer une erreur de validation (400) et un conflit d'email (409).

Vérifiez dans les outils réseau qu'il n'y a qu'un seul en-tête `Authorization: Bearer <token>`. **Masquez le token et les mots de passe dans toutes les captures.**

## 7. Format des erreurs

```json
{"status":400,"message":"Données invalides","errors":{"price":"Le prix doit être strictement positif"},"path":"/api/products"}
```
`400` donnée invalide / rôle inconnu / identifiant mal formé / JSON illisible · `401` connexion incorrecte ou token absent, invalide, expiré · `403` rôle insuffisant · `404` ressource absente · `409` email déjà utilisé. Aucune erreur n'expose mot de passe, token, hachage, SQL ou trace.

## 8. Tests

Les tests d'intégration utilisent PostgreSQL dans une base **séparée** (`tp_rest_test`, recréée à chaque exécution) avec la vraie configuration de sécurité.

```bash
export TEST_DB_URL=jdbc:postgresql://localhost:5432/tp_rest_test
export TEST_DB_USERNAME=tp_api
export TEST_DB_PASSWORD="<mot_de_passe_local_a_definir>"
mvn test
```
La clé JWT des tests est générée aléatoirement à chaque exécution. Couverture : validations limites (noms, email, mot de passe, rôle, description, prix), deux CRUD, inscription USER, connexions réussies/refusées, tokens absents/altérés/non signés/expirés, accès par rôle, changement de mot de passe, conservation du hachage, suppression de compte et changement de rôle avec token déjà émis, 404/409/400, doublon d'email refusé par PostgreSQL (`PostgresPersistenceIT`), documentation publique, absence de cookie de session.

## 9. Choix de sécurité et limites

- **BCrypt** pour tous les mots de passe ; jamais de double hachage ; mot de passe jamais modifié (espaces conservés). BCrypt lit 72 **octets** : un mot de passe de 72 caractères mais dépassant 72 octets UTF-8 est refusé.
- **JWT HS256**, valable 900 s (`JWT_TTL_SECONDS`), sujet = identifiant de l'utilisateur, plus `iat` et `exp`. Signature, algorithme et expiration vérifiés ; tokens non signés, modifiés ou mal formés refusés. Les tokens ne sont jamais journalisés.
- **Sans session serveur**, sans formulaire de connexion, sans HTTP Basic. **CSRF désactivé** : le token transite uniquement par l'en-tête `Authorization`, aucun cookie d'authentification n'est utilisé, donc un site tiers ne peut pas déclencher de requête authentifiée à l'insu de l'utilisateur.
- À chaque requête, le compte du sujet est rechargé en base : compte supprimé → `401` ; compte rétrogradé → droits ADMIN perdus dès la requête suivante. Les rôles `USER`/`ADMIN` correspondent aux autorités `ROLE_USER`/`ROLE_ADMIN`.
- **Limites volontaires du TP** : pas de renouvellement de token ni de révocation après changement de mot de passe ; un token déjà émis reste valide jusqu'à son expiration tant que le compte existe (ses droits actuels sont contrôlés).
- Un cadenas dans Swagger ne protège rien : les droits réels sont appliqués par Spring Security.
