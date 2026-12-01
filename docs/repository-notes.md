# Atelier 3 — Notes sur la couche Repository

Projet **autoloc-api** (`tn.esprit.digachiahmed4iet4`) — couche `Repository` en Spring Data JPA.

## 1. Interfaces créées

Les neuf interfaces du package `Repository` sont préfixées `I` et étendent
`JpaRepository<Entité, Long>`. L'annotation `@Repository` n'est pas nécessaire :
Spring Data génère le proxy au démarrage à partir de la simple interface.

| Entité (package `Domain`) | Interface (package `Repository`) |
|---------------------------|----------------------------------|
| Agence                    | `IAgenceRepository`              |
| Employe                   | `IEmployeRepository`             |
| Vehicule                  | `IVehiculeRepository`            |
| Equipement                | `IEquipementRepository`          |
| Client                    | `IClientRepository`              |
| Reservation               | `IReservationRepository`         |
| Contrat                   | `IContratRepository`             |
| Paiement                  | `IPaiementRepository`            |
| Maintenance               | `IMaintenanceRepository`         |

Au démarrage, les logs doivent indiquer : `Found 9 JPA repository interfaces`.

## 2. Choix de l'interface

Toutes les interfaces étendent `JpaRepository`, l'interface complète retenue pour
AutoLoc. Elle cumule CRUD, listes, tri, pagination et les méthodes propres à JPA
(`flush`, `saveAndFlush`, suppression en lot).

| Interface              | Étend                         | Justification |
|------------------------|-------------------------------|---------------|
| `IContratRepository`   | `JpaRepository<Contrat, Long>`| CRUD complet, `findAll` renvoie une `List`, `saveAndFlush` disponible. Permet d'observer cascade et `orphanRemoval` sur les `Paiement`. |
| `IPaiementRepository`  | `JpaRepository<Paiement, Long>`| Le paiement est une composition du contrat ; le repository existe pour lire les paiements, mais le code métier passe par le Contrat pour créer ou retirer un paiement. |
| `IVehiculeRepository`  | `JpaRepository<Vehicule, Long>`| CRUD exposé par le contrôleur REST (add, findAll, getById, update, delete). |
| Les 6 autres (`IAgenceRepository`, `IEmployeRepository`, `IEquipementRepository`, `IClientRepository`, `IReservationRepository`, `IMaintenanceRepository`) | `JpaRepository<Entité, Long>` | Application JPA complète : CRUD, listes, tri, pagination, `flush`. |

### Rappel — différences entre interfaces

- `Repository<T, ID>` : interface marqueur, aucune méthode ; on recopie les
  signatures voulues (utile pour un repository en lecture seule).
- `CrudRepository<T, ID>` : CRUD de base ; `findAll` renvoie un `Iterable`.
- `ListCrudRepository<T, ID>` : idem, mais `findAll`/`findAllById`/`saveAll`
  renvoient une `List` (plus pratique : `size()`, `get(i)`, `stream()`).
- `PagingAndSortingRepository<T, ID>` : tri et pagination ; depuis Spring Data 3
  il **n'étend plus** `CrudRepository`, il faut le combiner.
- `JpaRepository<T, ID>` : réunit tout (version `List`) + `flush`,
  `saveAndFlush`, `getReferenceById`, `deleteAllInBatch`.

### Limites des suppressions en lot

`deleteAllInBatch` / `deleteAllByIdInBatch` émettent un seul `DELETE` et
**contournent le contexte de persistance** : la cascade `REMOVE` et
`orphanRemoval` **ne s'appliquent pas**. Supprimer ainsi des `Contrat`
laisserait des `Paiement` orphelins ou ferait échouer la requête sur la
contrainte de clé étrangère. Les suppressions via `deleteById`/`delete`
passent, elles, par le contexte de persistance et déclenchent la cascade.

### Comportement de `save`

- Identifiant `null` (entité nouvelle) → `persist` : `INSERT`. L'id est attribué
  par MySQL (`IDENTITY`) et renseigné dans l'objet **retourné**.
- Identifiant renseigné (entité existante) → `merge` : `SELECT` puis `UPDATE` si
  des champs ont changé. **Utiliser l'objet retourné**, qui peut différer de
  celui passé en paramètre.

## 3. Anomalies SonarQube for IDE (SonarLint) relevées et corrigées

Les anomalies suivantes ont été détectées lors de la mise en place de la couche
Repository et de la couche Service, puis corrigées.

| Anomalie SonarQube for IDE | Règle / explication | Correction apportée |
|----------------------------|---------------------|---------------------|
| Interface `IVehiculeRepository` déclarée imbriquée dans une interface du même nom, accolade manquante — ne compilait pas | Code mort / erreur structurelle : une seule interface top-level doit exister par fichier | Réécrite en une seule interface `public interface IVehiculeRepository extends JpaRepository<Vehicule, Long>` |
| Méthode dupliquée `getById(long)` renvoyant `null` et `findAll()` renvoyant `List.of()` dans `VehiculeServiceImpl` | Code mort / méthode inutile ("dead store", valeur de retour constante ignorant la dépendance) | Suppression du doublon ; les méthodes délèguent au repository (`findById(...).orElseThrow(...)`, `findAll()`) |
| Imports inutilisés `@Autowired` et `jakarta.annotation.PostConstruct` | Imports/annotations inutiles — mauvaise pratique Clean Code | Imports retirés ; injection par constructeur via Lombok `@RequiredArgsConstructor` |

À retenir : l'outil d'analyse statique ne remplace pas la relecture, mais il
détecte très tôt les défauts courants (imports inutilisés, nom non conforme,
code mort, `@Data` sur une entité).

## 4. Conventions Clean Code respectées

- Lombok ciblé sur les entités (`@Getter`, `@Setter`, `@NoArgsConstructor`,
  `@AllArgsConstructor`) — **pas de `@Data`** sur une entité JPA.
- Nommage `I...Repository` pour chaque interface.
- Absence de code mort et d'imports inutilisés.
