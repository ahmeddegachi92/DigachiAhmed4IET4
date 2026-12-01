package tn.esprit.digachiahmed4iet4.Services;

import tn.esprit.digachiahmed4iet4.Domain.CategorieVehicule;
import tn.esprit.digachiahmed4iet4.Domain.StatutVehicule;
import tn.esprit.digachiahmed4iet4.WebController.dto.NbVehiculesAgenceDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.VehiculeRequestDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.VehiculeResponseDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService {

    VehiculeResponseDTO findById(Long id);

    List<VehiculeResumeDTO> findAll();

    VehiculeResponseDTO create(VehiculeRequestDTO dto);

    void deleteById(Long id);

    VehiculeResponseDTO affecterEquipement(Long vehiculeId, Long equipementId);

    VehiculeResponseDTO desaffecterEquipement(Long vehiculeId, Long equipementId);

    VehiculeResponseDTO affecterAgence(Long vehiculeId, Long agenceId);

    VehiculeResponseDTO desaffecterAgence(Long vehiculeId);

    // Keywords K1 - K10
    List<VehiculeResumeDTO> findByMarque(String marque);

    List<VehiculeResumeDTO> findByCategorieEtStatut(CategorieVehicule categorie, StatutVehicule statut);

    List<VehiculeResumeDTO> findByTarifEntre(BigDecimal min, BigDecimal max);

    List<VehiculeResumeDTO> findByModeleMotCle(String motCle);

    List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories);

    boolean existsImmatriculation(String immatriculation);

    long countByStatut(StatutVehicule statut);

    List<VehiculeResumeDTO> findTop3MoinsChers();

    List<VehiculeResumeDTO> findByAgence(Long agenceId);

    List<VehiculeResumeDTO> findSansAgence();

    // Jointures J1 - J8
    List<VehiculeResumeDTO> findByVilleAgence(String ville);

    List<VehiculeResumeDTO> findByEquipement(String libelle);

    List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n);

    List<VehiculeResumeDTO> findReservesParClient(Long clientId);

    List<VehiculeResumeDTO> findJamaisReserves();

    List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date);

    List<NbVehiculesAgenceDTO> compterParAgence();
}
