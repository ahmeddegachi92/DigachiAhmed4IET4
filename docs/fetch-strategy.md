# Atelier 2 — Stratégie Fetch & Cascade des associations

Projet **autoloc-api** (`tn.esprit.digachiahmed4iet4`).

Toutes les associations sont paramétrées en `FetchType.LAZY` par défaut
(principe : ne charger que ce que l'on demande explicitement, éviter le
chargement en cascade involontaire). Les cascades sont choisies au cas par cas
selon le cycle de vie des entités impliquées.

## 1. Tableau de synthèse

| # | Association | Côté propriétaire | `mappedBy` (côté inverse) | Fetch | Cascade | Autres |
|---|-------------|-------------------|---------------------------|-------|---------|--------|
| 1 | Contrat ↔ Paiement | `Paiement.contrat` (`@ManyToOne`) | `Contrat.paiements` (`@OneToMany`) | `LAZY` | `ALL` côté `Contrat` | `orphanRemoval=true` |
| 2 | Agence → Vehicule  | `Vehicule.agence`   (`@ManyToOne`) | `Agence.vehicules`  (`@OneToMany`) | `LAZY` | aucune               | — |
| 3 | Agence → Employe   | `Employe.agence`    (`@ManyToOne`) | `Agence.employes`   (`@OneToMany`) | `LAZY` | aucune               | — |
| 4 | Vehicule ↔ Equipement | `Vehicule.equipements` (`@ManyToMany`) | `Equipement.vehicules` (`@ManyToMany(mappedBy)`) | `LAZY` | aucune | `@JoinTable(name="vehicule_equipement", joinColumns=id_vehicule, inverseJoinColumns=id_equipement)`, `Set<>` |
| 5 | Client → Reservation | `Reservation.client` (`@ManyToOne`) | `Client.reservations` (`@OneToMany`) | `LAZY` | `PERSIST` côté `Client` | — |
| 6 | Reservation → Vehicule | `Reservation.vehicule` (`@ManyToOne`) | — (unidirectionnelle) | `LAZY` | aucune               | — |
| 7 | Reservation ↔ Contrat | `Contrat.reservation` (`@OneToOne`, `@JoinColumn(name="id_reservation")`) | `Reservation.contrat` (`@OneToOne(mappedBy)`) | `LAZY` | `ALL` côté `Reservation` | FK `id_reservation` dans `contrat` |
| 8 | Vehicule → Maintenance | `Maintenance.vehicule` (`@ManyToOne`) | `Vehicule.maintenances` (`@OneToMany`) | `LAZY` | `PERSIST` côté `Vehicule` | — |

## 2. Justifications

### 1. Contrat ↔ Paiement — `cascade=ALL`, `orphanRemoval=true`
Un paiement n'a pas de sens sans son contrat (composition forte). Supprimer
le contrat doit supprimer ses paiements (`cascade=REMOVE`), et retirer un
paiement de la collection doit déclencher sa suppression en base
(`orphanRemoval=true`).

### 2. Agence → Vehicule — aucune cascade
Un véhicule survit à son agence : si l'agence est supprimée, les véhicules ne
doivent pas l'être. Pas de cascade. Côté inverse `LAZY` pour ne pas tirer la
flotte quand on charge une agence.

### 3. Agence → Employe — aucune cascade
Même règle que pour `Vehicule` : les employés survivent à l'agence (ils
peuvent être réaffectés).

### 4. Vehicule ↔ Equipement — `@ManyToMany`, `Set<>`, aucune cascade
Les équipements sont des ressources **partagées** entre plusieurs véhicules.
Supprimer un véhicule ne doit pas supprimer les équipements. Table de
jointure nommée explicitement `vehicule_equipement` avec `id_vehicule` /
`id_equipement`. `Set<>` (consigne Atelier 2) évite les doublons dans la
collection.

### 5. Client → Reservation — `cascade=PERSIST`
Quand on persiste un client avec des réservations initiales, Hibernate les
persiste aussi en cascade. Pas de `REMOVE` en revanche : supprimer un client
sans supprimer son historique métier (la décision est faite ailleurs).

### 6. Reservation → Vehicule — unidirectionnelle, aucune cascade
Le véhicule est indépendant de la réservation : un véhicule peut exister sans
jamais avoir été réservé. Association unidirectionnelle, donc pas de côté
inverse.

### 7. Reservation ↔ Contrat — `cascade=ALL` côté `Reservation`, `OneToOne`
Le cycle de vie du contrat suit celui de sa réservation : supprimer la
réservation supprime le contrat (et donc ses paiements, par cascade
transitive — cf. #1). La FK `id_reservation` est portée côté `contrat` (côté
propriétaire).

### 8. Vehicule → Maintenance — `cascade=PERSIST`
Enregistrer un véhicule avec ses maintenances programmées déclenche la
persistance en cascade des maintenances. Pas de `REMOVE` : l'historique des
maintenances d'un véhicule supprimé est une décision métier, pas technique.

## 3. Rappels — pourquoi `LAZY` partout

- `EAGER` sur un `@ManyToOne` ou un `@OneToOne` provoque le chargement
  automatique de l'entité liée à chaque `find` — vite ingérable quand les
  entités s'enchaînent (Reservation → Vehicule → Agence → Employes…).
- `LAZY` différé le chargement au premier accès à la propriété ; combiné à
  `spring.jpa.open-in-view=false` (déjà actif dans
  `application.properties`), cela force à décider explicitement dans la
  couche service ce qu'on charge et quand.
- Les cascades `ALL`/`REMOVE` ne sont utilisées que là où l'entité liée **n'a
  pas de vie propre** (`Paiement` par rapport à `Contrat`, `Contrat` par
  rapport à `Reservation`).
