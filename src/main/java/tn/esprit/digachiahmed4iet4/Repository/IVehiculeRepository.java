package tn.esprit.digachiahmed4iet4.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.digachiahmed4iet4.Domain.CategorieVehicule;
import tn.esprit.digachiahmed4iet4.Domain.StatutVehicule;
import tn.esprit.digachiahmed4iet4.Domain.Vehicule;
import tn.esprit.digachiahmed4iet4.WebController.dto.NbVehiculesAgenceDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    List<Vehicule> findByCategorie(CategorieVehicule categorie);

    List<Vehicule> findByTarifJournalierBetween(BigDecimal min, BigDecimal max);

    // ============== Methodes Keywords ==============

    // K1 - vehicules d'une marque
    List<Vehicule> findByMarque(String marque);

    // K2 - vehicules d'une categorie ET d'un statut
    List<Vehicule> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    // K3 - tarif entre min et max, tries par tarif croissant
    List<Vehicule> findByTarifJournalierBetweenOrderByTarifJournalierAsc(BigDecimal min, BigDecimal max);

    // K4 - modele contenant un mot-cle, sans tenir compte de la casse
    List<Vehicule> findByModeleContainingIgnoreCase(String motCle);

    // K5 - vehicules appartenant a une liste de categories
    List<Vehicule> findByCategorieIn(List<CategorieVehicule> categories);

    // K6 - une immatriculation existe-t-elle deja ?
    boolean existsByImmatriculation(String immatriculation);

    // K7 - nombre de vehicules dans un statut
    long countByStatut(StatutVehicule statut);

    // K8 - les 3 vehicules les moins chers
    List<Vehicule> findTop3ByOrderByTarifJournalierAsc();

    // K9 - vehicules d'une agence (par son id)
    List<Vehicule> findByAgence_IdAgence(Long agenceId);

    // K10 - vehicules sans agence
    List<Vehicule> findByAgenceIsNull();

    // ============== Requetes JPQL (jointures) ==============

    // J1 - vehicules des agences d'une ville
    @Query("SELECT v FROM Vehicule v JOIN v.agence a WHERE a.ville = :ville")
    List<Vehicule> findByVilleAgence(@Param("ville") String ville);

    // J2 - vehicules possedant un equipement donne
    @Query("SELECT DISTINCT v FROM Vehicule v JOIN v.equipements e WHERE e.libelle = :libelle")
    List<Vehicule> findByEquipement(@Param("libelle") String libelle);

    // J3 - vehicules possedant au moins N equipements
    @Query("""
            SELECT v FROM Vehicule v JOIN v.equipements e
            GROUP BY v
            HAVING COUNT(e) >= :n
            """)
    List<Vehicule> findAvecAuMoinsNEquipements(@Param("n") long n);

    // J4 - vehicules deja reserves par un client
    @Query("SELECT DISTINCT v FROM Vehicule v JOIN v.reservations r JOIN r.client c WHERE c.idClient = :clientId")
    List<Vehicule> findReservesParClient(@Param("clientId") Long clientId);

    // J5 - vehicules jamais reserves
    @Query("SELECT v FROM Vehicule v LEFT JOIN v.reservations r WHERE r IS NULL")
    List<Vehicule> findJamaisReserves();

    // J6 - vehicules en maintenance a une date
    @Query("SELECT DISTINCT v FROM Vehicule v JOIN v.maintenances m WHERE :date BETWEEN m.dateDebut AND m.dateFin")
    List<Vehicule> findEnMaintenanceLe(@Param("date") LocalDate date);

    // J7 - un vehicule avec son agence et ses equipements en une seule requete
    @Query("SELECT v FROM Vehicule v LEFT JOIN FETCH v.agence LEFT JOIN FETCH v.equipements WHERE v.idVehicule = :id")
    Optional<Vehicule> findByIdAvecEquipements(@Param("id") Long id);

    // J8 - nombre de vehicules par agence, directement en DTO
    @Query("""
            SELECT new tn.esprit.digachiahmed4iet4.WebController.dto.NbVehiculesAgenceDTO(a.nom, COUNT(v))
            FROM Agence a LEFT JOIN a.vehicules v
            GROUP BY a.idAgence, a.nom
            """)
    List<NbVehiculesAgenceDTO> compterParAgence();
}
