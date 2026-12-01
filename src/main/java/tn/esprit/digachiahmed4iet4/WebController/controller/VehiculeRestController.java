package tn.esprit.digachiahmed4iet4.WebController.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.digachiahmed4iet4.Domain.CategorieVehicule;
import tn.esprit.digachiahmed4iet4.Domain.StatutVehicule;
import tn.esprit.digachiahmed4iet4.Services.IVehiculeService;
import tn.esprit.digachiahmed4iet4.WebController.dto.NbVehiculesAgenceDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.VehiculeRequestDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.VehiculeResponseDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeRestController {

    private final IVehiculeService vehiculeService;

    @GetMapping
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeService.findAll();
    }

    @GetMapping("/{id}")
    public VehiculeResponseDTO findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @PostMapping
    public ResponseEntity<VehiculeResponseDTO> create(@Valid @RequestBody VehiculeRequestDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeService.create(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{vehiculeId}/equipements/{equipementId}")
    public VehiculeResponseDTO affecterEquipement(@PathVariable Long vehiculeId, @PathVariable Long equipementId) {
        return vehiculeService.affecterEquipement(vehiculeId, equipementId);
    }

    @DeleteMapping("/{vehiculeId}/equipements/{equipementId}")
    public VehiculeResponseDTO desaffecterEquipement(@PathVariable Long vehiculeId, @PathVariable Long equipementId) {
        return vehiculeService.desaffecterEquipement(vehiculeId, equipementId);
    }

    @PutMapping("/{vehiculeId}/agence/{agenceId}")
    public VehiculeResponseDTO affecterAgence(@PathVariable Long vehiculeId, @PathVariable Long agenceId) {
        return vehiculeService.affecterAgence(vehiculeId, agenceId);
    }

    @DeleteMapping("/{vehiculeId}/agence")
    public VehiculeResponseDTO desaffecterAgence(@PathVariable Long vehiculeId) {
        return vehiculeService.desaffecterAgence(vehiculeId);
    }

    // =============== Keywords K1 - K10 ===============

    // K1
    @GetMapping("/recherche/marque/{marque}")
    public List<VehiculeResumeDTO> findByMarque(@PathVariable String marque) {
        return vehiculeService.findByMarque(marque);
    }

    // K2
    @GetMapping("/recherche/categorie/{categorie}/statut/{statut}")
    public List<VehiculeResumeDTO> findByCategorieEtStatut(
            @PathVariable CategorieVehicule categorie,
            @PathVariable StatutVehicule statut) {
        return vehiculeService.findByCategorieEtStatut(categorie, statut);
    }

    // K3
    @GetMapping("/recherche/tarif/{min}/{max}")
    public List<VehiculeResumeDTO> findByTarifEntre(
            @PathVariable BigDecimal min,
            @PathVariable BigDecimal max) {
        return vehiculeService.findByTarifEntre(min, max);
    }

    // K4
    @GetMapping("/recherche/modele/{motCle}")
    public List<VehiculeResumeDTO> findByModeleMotCle(@PathVariable String motCle) {
        return vehiculeService.findByModeleMotCle(motCle);
    }

    // K5
    @GetMapping("/recherche/categories/{categories}")
    public List<VehiculeResumeDTO> findByCategories(@PathVariable List<CategorieVehicule> categories) {
        return vehiculeService.findByCategories(categories);
    }

    // K6
    @GetMapping("/recherche/immatriculation/{immatriculation}/exists")
    public boolean existsImmatriculation(@PathVariable String immatriculation) {
        return vehiculeService.existsImmatriculation(immatriculation);
    }

    // K7
    @GetMapping("/recherche/statut/{statut}/count")
    public long countByStatut(@PathVariable StatutVehicule statut) {
        return vehiculeService.countByStatut(statut);
    }

    // K8
    @GetMapping("/recherche/top3-moins-chers")
    public List<VehiculeResumeDTO> findTop3MoinsChers() {
        return vehiculeService.findTop3MoinsChers();
    }

    // K9
    @GetMapping("/recherche/agence/{agenceId}")
    public List<VehiculeResumeDTO> findByAgence(@PathVariable Long agenceId) {
        return vehiculeService.findByAgence(agenceId);
    }

    // K10
    @GetMapping("/recherche/sans-agence")
    public List<VehiculeResumeDTO> findSansAgence() {
        return vehiculeService.findSansAgence();
    }

    // =============== Jointures J1 - J8 ===============

    // J1
    @GetMapping("/jointure/ville/{ville}")
    public List<VehiculeResumeDTO> findByVilleAgence(@PathVariable String ville) {
        return vehiculeService.findByVilleAgence(ville);
    }

    // J2
    @GetMapping("/jointure/equipement/{libelle}")
    public List<VehiculeResumeDTO> findByEquipement(@PathVariable String libelle) {
        return vehiculeService.findByEquipement(libelle);
    }

    // J3
    @GetMapping("/jointure/min-equipements/{n}")
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(@PathVariable long n) {
        return vehiculeService.findAvecAuMoinsNEquipements(n);
    }

    // J4
    @GetMapping("/jointure/reserves-par-client/{clientId}")
    public List<VehiculeResumeDTO> findReservesParClient(@PathVariable Long clientId) {
        return vehiculeService.findReservesParClient(clientId);
    }

    // J5
    @GetMapping("/jointure/jamais-reserves")
    public List<VehiculeResumeDTO> findJamaisReserves() {
        return vehiculeService.findJamaisReserves();
    }

    // J6
    @GetMapping("/jointure/en-maintenance/{date}")
    public List<VehiculeResumeDTO> findEnMaintenanceLe(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return vehiculeService.findEnMaintenanceLe(date);
    }

    // J8
    @GetMapping("/jointure/compter-par-agence")
    public List<NbVehiculesAgenceDTO> compterParAgence() {
        return vehiculeService.compterParAgence();
    }
}
