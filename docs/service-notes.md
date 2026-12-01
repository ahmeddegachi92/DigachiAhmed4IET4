# Atelier 4 — Note : IoC, DI et couche Service

## A. Modes d'injection comparés

| Critère                              | Injection constructeur (`@RequiredArgsConstructor`) | Injection attribut (`@Autowired` champ) |
|--------------------------------------|-----------------------------------------------------|------------------------------------------|
| Champ `final` possible ?             | Oui                                                 | Non                                       |
| Dépendance visible dans la signature | Oui, dans le constructeur généré par Lombok         | Non, cachée dans la classe                |
| Utilisation avec `new` hors conteneur| Impossible sans fournir la dépendance (objet valide)| Possible mais dépendance `null` → NPE     |
| Signalé par SonarQube for IDE        | Non                                                 | Oui (règle S6813 : préférer le constructeur) |

## B. Services

| Service                 | Dépendances injectées     | Mode         | Justification                                                                 |
|-------------------------|---------------------------|--------------|-------------------------------------------------------------------------------|
| `AgenceServiceImpl`     | `IAgenceRepository`       | Constructeur | `@RequiredArgsConstructor` + champ `final` ; Spring résout le proxy Spring Data. |
| `EmployeServiceImpl`    | `IEmployeRepository`      | Constructeur | Idem — abstraction `I…Repository`, service immuable.                          |
| `VehiculeServiceImpl`   | `IVehiculeRepository`     | Constructeur | Même convention ; dépendance obligatoire et explicite.                        |
| `EquipementServiceImpl` | `IEquipementRepository`   | Constructeur | Même convention.                                                              |
| `ClientServiceImpl`     | `IClientRepository`       | Constructeur | Même convention.                                                              |
| `ReservationServiceImpl`| `IReservationRepository`  | Constructeur | Même convention.                                                              |
| `ContratServiceImpl`    | `IContratRepository`      | Constructeur | Fil rouge de l'atelier ; service du Contrat.                                  |
| `PaiementServiceImpl`   | `IPaiementRepository`     | Constructeur | Lecture seule (pas d'écriture : les paiements passent par le Contrat).         |
| `MaintenanceServiceImpl`| `IMaintenanceRepository`  | Constructeur | Même convention.                                                              |

## C. Messages d'erreur du conteneur

### Message 1 — `NoSuchBeanDefinitionException` sur `IContratService`
- **Cause 1 (annotation)** : `ContratServiceImpl` n'a pas `@Service` (ou `@Component`) → le scan ne crée pas de bean pour l'interface.
- **Cause 2 (package)** : `ContratServiceImpl` est placé hors du package racine `tn.esprit.digachiahmed4iet4` → le scan Spring Boot ne l'atteint pas.
- **Correction** : ajouter `@Service` sur la classe d'implémentation et vérifier qu'elle est bien sous le package racine.

### Message 2 — `NoUniqueBeanDefinitionException` (2 beans `Notificateur`)
Deux corrections possibles :
- **Sur la classe** : annoter l'un des beans avec `@Primary` → il devient le candidat par défaut.
- **Sur le paramètre du constructeur** du consommateur : `@Qualifier("emailNotificateur")` pour choisir explicitement l'implémentation.

### Message 3 — Dépendance circulaire (`BeanCurrentlyInCreationException`)
L'injection par constructeur exige que la dépendance soit construite **avant** le bean qui en dépend. Si A dépend de B et B dépend de A, aucun des deux ne peut être construit en premier : Spring échoue au démarrage.
**Piste de conception** : extraire la responsabilité commune dans un troisième bean (ex. `TarificationService`) dont A et B dépendent, au lieu de se référencer mutuellement.

## D. Anomalies SonarQube for IDE

| Règle    | Explication                                                                 | Correction                                                        |
|----------|-----------------------------------------------------------------------------|-------------------------------------------------------------------|
| S6813    | Préférer l'injection par constructeur à l'injection par attribut.           | Restaurer `@RequiredArgsConstructor` et le champ `final`.         |
| S112     | Ne pas lever d'exception générique (`RuntimeException`).                    | Lever `ResourceNotFoundException` (exception métier dédiée).      |
| S1128    | Import inutile (`EntityNotFoundException`) non référencé dans le fichier.   | Supprimer l'import.                                               |

## E. Questions de compréhension

1. **Où est le `new` de `ContratServiceImpl` et qui l'exécute ?**
   Il n'est écrit nulle part dans notre code : le conteneur Spring l'instancie au démarrage (phase d'instanciation du cycle de vie), via le constructeur généré par Lombok, en lui fournissant le proxy `IContratRepository`.

2. **Pourquoi un contrôleur dépendra-t-il de `IContratService` et non de `ContratServiceImpl` ?**
   Pour dépendre d'une **abstraction** et non d'une implémentation : on peut changer d'implémentation (test, mock, autre stratégie métier) sans toucher au contrôleur. C'est le principe de l'inversion de dépendances.

3. **Pourquoi un service singleton doit-il rester sans état ?**
   Parce qu'une seule instance est partagée par tous les threads : un attribut mutable deviendrait un état global concurrent. Exemple de bug : stocker `currentContrat` dans un champ, deux requêtes simultanées écraseraient mutuellement la donnée et chaque client lirait le contrat de l'autre.

4. **Pourquoi `update` charge-t-il l'entité existante avant d'appeler `save` ?**
   Passer directement l'objet reçu à `save` écraserait toutes les colonnes (y compris celles non envoyées, remises à `null`) et, avec `orphanRemoval = true`, viderait la collection de paiements du contrat. Charger puis recopier les champs modifiables préserve l'identifiant et les associations.

5. **Quelle différence entre `@Component` et `@Bean` ? Entre `@Primary` et `@Qualifier` ? Pourquoi `IPaiementService` n'expose-t-il ni création, ni modification, ni suppression ?**
   - `@Component` (et ses spécialisations `@Service`, `@Repository`, `@Controller`) déclare un bean **sur une classe** détectée par le scan. `@Bean` déclare un bean **sur une méthode** d'une classe `@Configuration`, utile pour des classes qu'on ne peut pas annoter (JDK, bibliothèque externe).
   - `@Primary` désigne le **candidat par défaut** quand plusieurs beans partagent le même type (posé sur la classe). `@Qualifier("nom")` fait un **choix explicite** au point d'injection.
   - Un paiement n'existe que **rattaché à un contrat** (composition avec `cascade = ALL` et `orphanRemoval = true`). Création, modification et suppression passent donc par `IContratService` ; `IPaiementService` n'expose que la lecture (`findById`, `findAll`).
