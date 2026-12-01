# AutoLoc — Vue d'ensemble du projet

Application Spring Boot de gestion de location de véhicules (**AutoLoc**), construite incrémentalement à travers les ateliers de l'UP ASI à Esprit.

---

## 1. Stack technique

| Couche            | Technologie                              |
|-------------------|------------------------------------------|
| Langage           | Java 17                                  |
| Framework         | Spring Boot **3.4.1**                    |
| ORM               | Spring Data JPA + Hibernate 6            |
| Base de données   | MySQL 8 (schema `Autoloc`)               |
| Pool JDBC         | HikariCP                                 |
| Réduction boilerplate | Lombok                               |
| Documentation API | springdoc-openapi 2.8 (Swagger UI)       |
| Build             | Maven (via wrapper `mvnw`)               |
| Serveur embarqué  | Tomcat (port **8081**, context-path `/api`) |

---

## 2. Structure des packages

```
tn.esprit.digachiahmed4iet4
├── DigachiAhmed4Iet4Application.java     ← point d'entrée @SpringBootApplication
├── Domain                                ← entités JPA + énumérations
├── Repository                            ← interfaces Spring Data JPA
├── Services                              ← interfaces de la couche métier
│   └── Impls                             ← implémentations @Service
├── exception                             ← exceptions métier
└── WebController                         ← contrôleurs REST
```

---

## 3. Couche Domain (Ateliers 1 & 2)

**9 entités JPA** mappées sur MySQL, chacune avec `@Entity`, `@Table` et un identifiant auto-incrémenté.

| Entité        | Rôle métier                                            |
|---------------|--------------------------------------------------------|
| `Agence`      | Agence de location (nom, ville, adresse, téléphone)    |
| `Employe`     | Personnel d'une agence (rôle : AGENT ou MANAGER)       |
| `Vehicule`    | Véhicule du parc (immatriculation, marque, tarif…)     |
| `Equipement`  | Option ajoutée à un véhicule (GPS, siège bébé…)        |
| `Client`      | Client (nom, email unique, permis unique)              |
| `Reservation` | Réservation d'un véhicule par un client                |
| `Contrat`     | Contrat généré à partir d'une réservation (OneToOne)   |
| `Paiement`    | Paiement rattaché à un contrat (composition)           |
| `Maintenance` | Intervention sur un véhicule                           |

### Associations clés
- `Agence` **1—N** `Employe` / `Vehicule` (pas de cascade)
- `Vehicule` **N—M** `Equipement` (table de jointure)
- `Vehicule` **1—N** `Maintenance` (cascade PERSIST)
- `Client` **1—N** `Reservation` (cascade PERSIST)
- `Reservation` **1—1** `Contrat` (cascade ALL côté Reservation)
- `Contrat` **1—N** `Paiement` (cascade ALL + orphanRemoval — composition)

### Énumérations
- `CategorieVehicule` : BERLINE, CITADINE, SUV, UTILITAIRE
- `StatutVehicule` : DISPONIBLE, LOUE, MAINTENANCE
- `StatutReservation` : EN_ATTENTE, CONFIRMEE, ANNULEE, TERMINEE
- `RoleEmploye` : AGENT, MANAGER
- `ModePaiement` : CARTE, ESPECES, VIREMENT

### Conventions
- Lombok ciblé : `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor` (**pas** de `@Data`)
- `FetchType.LAZY` partout
- `@JsonIgnore` sur les collections côté `Vehicule` pour éviter les boucles de sérialisation

---

## 4. Couche Repository (Atelier 3)

**9 interfaces** `I<Entité>Repository` qui étendent `JpaRepository<Entité, Long>`.

Spring Data génère automatiquement l'implémentation à l'exécution (proxy `SimpleJpaRepository` → Hibernate → MySQL). Au démarrage, Spring log :

```
Finished Spring Data repository scanning in Xms. Found 9 JPA repository interfaces.
```

Pas d'annotation `@Repository` nécessaire sur une interface Spring Data.

---

## 5. Couche Exception (Atelier 4)

Un seul composant : `ResourceNotFoundException` dans `tn.esprit.digachiahmed4iet4.exception`.

```java
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String ressource, Long id) {
        super(ressource + " introuvable avec l'identifiant " + id);
    }
}
```

**Pourquoi ?** Pour traduire une absence en erreur métier explicite au lieu de propager un `Optional` vide ou un `null` depuis le Service.

---

## 6. Couche Service (Atelier 4)

**9 interfaces** `I<Entité>Service` + **9 implémentations** `<Entité>ServiceImpl`.

### Contrat CRUD standard (8 entités)
```java
<Entité> create(<Entité> entite);        // refuse un id non null
<Entité> findById(Long id);              // ResourceNotFoundException si absent
List<<Entité>> findAll();
<Entité> update(Long id, <Entité> entite); // charge l'existant, recopie, save
void deleteById(Long id);                // vérifie l'existence d'abord
```

### Exception : `IPaiementService`
Lecture seule (`findById`, `findAll`) — les paiements sont composés dans le Contrat (cascade + orphanRemoval), donc leur création/modification/suppression passe par `IContratService`.

### Choix de conception
| Choix                                 | Raison                                                                 |
|---------------------------------------|------------------------------------------------------------------------|
| `@Service` sur l'impl                 | Détection par scan Spring, classement dans la couche métier            |
| `@RequiredArgsConstructor` + `final`  | Injection par constructeur (immutable, testable, sans `@Autowired`)    |
| Dépendance sur `I…Repository`         | Dépendance sur une abstraction, pas une implémentation                 |
| `create` refuse un id non null        | Sinon `save` ferait un `merge` (risque d'écrasement)                   |
| `update` charge puis recopie          | Sinon on écraserait les colonnes non envoyées (NULL) et les relations  |
| `findById` lève une exception         | Erreur métier explicite, pas un `Optional` qui remonte au contrôleur   |
| `deleteById` vérifie l'existence      | `deleteById` du repository ne lève rien si l'id n'existe pas           |

### Règles de gestion (par entité)
| Entité        | Règle appliquée dans le Service                                     |
|---------------|---------------------------------------------------------------------|
| `Agence`      | Nom obligatoire                                                     |
| `Employe`     | Nom et rôle obligatoires                                            |
| `Vehicule`    | `tarifJournalier` ≥ 0                                               |
| `Equipement`  | Libellé obligatoire                                                 |
| `Client`      | Nom et email obligatoires                                           |
| `Reservation` | `dateFin` ≥ `dateDebut`                                             |
| `Contrat`     | `montantTotal` ≥ 0 ; suppression → cascade sur les paiements        |
| `Paiement`    | Lecture seule (pas de création/modification/suppression directe)    |
| `Maintenance` | `dateFin` ≥ `dateDebut`                                             |

Violation → `IllegalArgumentException` avec message clair.

---

## 7. Couche Web (Atelier 5 à venir)

Un seul contrôleur pour l'instant : `VehiculeRestController` (hérité de l'Atelier 3).

### Endpoints exposés
```
POST   /vehicules/add           crée un véhicule
GET    /vehicules/all           liste tous les véhicules
GET    /vehicules/{id}          récupère un véhicule
PUT    /vehicules/update/{id}   met à jour un véhicule
DELETE /vehicules/{id}          supprime un véhicule
```

Les 8 autres entités auront leurs contrôleurs à l'Atelier 5.

---

## 8. Configuration (`application.properties`)

```properties
spring.application.name=DigachiAhmed4IET4
spring.datasource.url=jdbc:mysql://localhost:3306/Autoloc?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=
spring.jpa.show-sql=true
spring.jpa.hibernate.ddl-auto=update
server.port=8081
server.servlet.context-path=/api
```

- La base `Autoloc` est créée automatiquement au premier démarrage
- `ddl-auto=update` : Hibernate adapte le schéma aux entités (ajout de colonnes, pas de drop)
- Les logs SQL sont affichés dans la console

---

## 9. Documentation API — Swagger UI

**springdoc-openapi** est activé dès que la dépendance est présente dans `pom.xml`. Une fois l'app démarrée :

| URL                                                | Contenu                        |
|----------------------------------------------------|--------------------------------|
| http://localhost:8081/api/swagger-ui.html          | Interface web interactive      |
| http://localhost:8081/api/v3/api-docs              | Spécification OpenAPI (JSON)   |

Chaque contrôleur REST ajouté apparaît automatiquement (pas d'annotation supplémentaire requise).

---

## 10. Lancement du projet

### Prérequis
- JDK 17 (Microsoft OpenJDK, Temurin, ou JetBrains Runtime)
- MySQL 8 démarré sur le port 3306 (XAMPP, WAMP ou service Windows)
- Maven (optionnel : le wrapper `mvnw` est inclus)

### Démarrer
```bash
./mvnw spring-boot:run
```

Logs attendus :
```
Found 9 JPA repository interfaces
Tomcat started on port 8081 (http) with context path '/api'
Started DigachiAhmed4Iet4Application in X.Xs
```

Arrêter : `Ctrl+C` dans le terminal.

---

## 11. Flux complet d'une requête (exemple : créer un véhicule)

```
Swagger UI
    │
    ▼  POST http://localhost:8081/api/vehicules/add
       Body JSON {"immatriculation": "TN-123-ABC", ...}
    │
    ▼
VehiculeRestController.create(Vehicule)
    │  délègue à l'interface du Service
    ▼
IVehiculeService ─────► VehiculeServiceImpl.create(Vehicule)
                             │  valide (tarif ≥ 0, id null)
                             ▼
                        IVehiculeRepository ─────► SimpleJpaRepository.save()
                                                        │
                                                        ▼
                                                   Hibernate → INSERT INTO vehicule
                                                        │
                                                        ▼
                                                      MySQL (table vehicule)
    ◄─────────────────── retour du Vehicule avec son idVehicule généré
    │
    ▼
Réponse HTTP 200 + JSON du véhicule créé
```

---

## 12. Historique des ateliers

| Atelier | Contenu                                                          | Statut |
|---------|------------------------------------------------------------------|--------|
| 1 & 2   | Entités JPA + énumérations + associations                        | ✅     |
| 3       | Repositories Spring Data JPA (9 interfaces)                      | ✅     |
| 4       | Couche Service + exception métier + IoC/DI par constructeur      | ✅     |
| 5       | Contrôleurs REST pour les 8 entités restantes                    | ⏳     |

---

## 13. Fichiers de référence dans le dépôt

- `docs/service-notes.md` — note détaillée de l'Atelier 4 (sections A à E)
- `docs/project-overview.md` — ce document
- `postman/` — collections Postman pour tester les endpoints
- `pom.xml` — dépendances Maven
- `src/main/resources/application.properties` — config Spring Boot
