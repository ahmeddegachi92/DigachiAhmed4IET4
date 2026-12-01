package tn.esprit.digachiahmed4iet4;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.digachiahmed4iet4.Domain.Agence;
import tn.esprit.digachiahmed4iet4.Domain.CategorieVehicule;
import tn.esprit.digachiahmed4iet4.Domain.Equipement;
import tn.esprit.digachiahmed4iet4.Domain.StatutVehicule;
import tn.esprit.digachiahmed4iet4.Domain.Vehicule;
import tn.esprit.digachiahmed4iet4.Repository.IAgenceRepository;
import tn.esprit.digachiahmed4iet4.Repository.IEquipementRepository;
import tn.esprit.digachiahmed4iet4.Repository.IVehiculeRepository;
import tn.esprit.digachiahmed4iet4.Services.Impls.VehiculeServiceImpl;
import tn.esprit.digachiahmed4iet4.WebController.controller.VehiculeRestController;
import tn.esprit.digachiahmed4iet4.WebController.dto.NbVehiculesAgenceDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.VehiculeMapper;
import tn.esprit.digachiahmed4iet4.WebController.dto.VehiculeRequestDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.VehiculeResponseDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.VehiculeResumeDTO;
import tn.esprit.digachiahmed4iet4.exception.GlobalExceptionHandler;
import tn.esprit.digachiahmed4iet4.exception.ResourceNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class VehiculeTpTests {

    @Mock
    private IVehiculeRepository vehiculeRepository;

    @Mock
    private IEquipementRepository equipementRepository;

    @Mock
    private IAgenceRepository agenceRepository;

    private VehiculeMapper vehiculeMapper;
    private VehiculeServiceImpl vehiculeService;
    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private Validator validator;

    private Agence agence;
    private Vehicule vehicule;

    @BeforeEach
    void setUp() {
        vehiculeMapper = Mappers.getMapper(VehiculeMapper.class);
        vehiculeService = new VehiculeServiceImpl(
                vehiculeRepository, equipementRepository, agenceRepository, vehiculeMapper);
        mockMvc = MockMvcBuilders.standaloneSetup(new VehiculeRestController(vehiculeService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
        objectMapper = new ObjectMapper();
        validator = Validation.buildDefaultValidatorFactory().getValidator();

        agence = new Agence();
        agence.setIdAgence(1L);
        agence.setNom("Agence Tunis Centre");
        agence.setVille("Tunis");

        Equipement gps = new Equipement();
        gps.setIdEquipement(10L);
        gps.setLibelle("GPS");

        vehicule = new Vehicule();
        vehicule.setIdVehicule(5L);
        vehicule.setImmatriculation("120TU1001");
        vehicule.setMarque("Peugeot");
        vehicule.setModele("208");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("95.00"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        vehicule.setAgence(agence);
        vehicule.setEquipements(Set.of(gps));
    }

    @Test
    void mapperConvertsEntityToResponseAndResumeAndBack() {
        VehiculeResponseDTO dto = vehiculeMapper.toDto(vehicule);
        assertThat(dto.id()).isEqualTo(5L);
        assertThat(dto.agenceNom()).isEqualTo("Agence Tunis Centre");
        assertThat(dto.equipements()).containsExactly("GPS");

        VehiculeResumeDTO resume = vehiculeMapper.toResumeDto(vehicule);
        assertThat(resume).isEqualTo(new VehiculeResumeDTO(5L, "120TU1001", "Peugeot", "208"));

        VehiculeRequestDTO request = new VehiculeRequestDTO(
                "200TU4567", "Renault", "Clio", CategorieVehicule.CITADINE, new BigDecimal("85.00"), 1L);
        Vehicule entity = vehiculeMapper.toEntity(request);
        assertThat(entity.getIdVehicule()).isNull();
        assertThat(entity.getStatut()).isEqualTo(StatutVehicule.DISPONIBLE);
        assertThat(entity.getAgence()).isNull();
        assertThat(entity.getEquipements()).isEmpty();
        assertThat(entity.getReservations()).isEmpty();
        assertThat(entity.getMaintenances()).isEmpty();
    }

    @Test
    void validationRulesRejectInvalidRequests() {
        VehiculeRequestDTO valid = new VehiculeRequestDTO(
                "120TU1001", "Peugeot", "208", CategorieVehicule.CITADINE, new BigDecimal("95.00"), 1L);
        assertThat(validator.validate(valid)).isEmpty();

        VehiculeRequestDTO badFormat = new VehiculeRequestDTO(
                "ABC-123", "Peugeot", "208", CategorieVehicule.CITADINE, new BigDecimal("95.00"), 1L);
        Set<ConstraintViolation<VehiculeRequestDTO>> formatViolations = validator.validate(badFormat);
        assertThat(formatViolations).extracting(v -> v.getPropertyPath().toString())
                .containsExactly("immatriculation");

        VehiculeRequestDTO multiInvalid = new VehiculeRequestDTO(
                "120TU1001", "Peugeot", "208", null, new BigDecimal("-10"), null);
        Set<ConstraintViolation<VehiculeRequestDTO>> multiViolations = validator.validate(multiInvalid);
        assertThat(multiViolations).extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("categorie", "tarifJournalier", "agenceId");
    }

    @Test
    void serviceFindByIdUsesJ7AndCreateChecksK6AndSyncsAgence() {
        when(vehiculeRepository.findByIdAvecEquipements(5L)).thenReturn(Optional.of(vehicule));
        VehiculeResponseDTO found = vehiculeService.findById(5L);
        assertThat(found.agenceNom()).isEqualTo("Agence Tunis Centre");
        verify(vehiculeRepository).findByIdAvecEquipements(5L);

        when(vehiculeRepository.findByIdAvecEquipements(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> vehiculeService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        VehiculeRequestDTO duplicateReq = new VehiculeRequestDTO(
                "120TU1001", "Peugeot", "208", CategorieVehicule.CITADINE, new BigDecimal("95.00"), 1L);
        when(vehiculeRepository.existsByImmatriculation("120TU1001")).thenReturn(true);
        assertThatThrownBy(() -> vehiculeService.create(duplicateReq))
                .isInstanceOf(IllegalArgumentException.class);

        VehiculeRequestDTO newReq = new VehiculeRequestDTO(
                "121TU2002", "Kia", "Sportage", CategorieVehicule.SUV, new BigDecimal("160.00"), 1L);
        when(vehiculeRepository.existsByImmatriculation("121TU2002")).thenReturn(false);
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> {
            Vehicule saved = inv.getArgument(0);
            saved.setIdVehicule(12L);
            return saved;
        });

        VehiculeResponseDTO created = vehiculeService.create(newReq);
        assertThat(created.id()).isEqualTo(12L);
        assertThat(created.statut()).isEqualTo(StatutVehicule.DISPONIBLE);
        assertThat(created.agenceNom()).isEqualTo("Agence Tunis Centre");
        assertThat(agence.getVehicules()).hasSize(1);
    }

    @Test
    void controllerEndpointsReturnExpectedStatusAndPayloads() throws Exception {
        when(vehiculeRepository.findAll()).thenReturn(List.of(vehicule));
        mockMvc.perform(get("/vehicules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].immatriculation").value("120TU1001"));

        when(vehiculeRepository.findByIdAvecEquipements(5L)).thenReturn(Optional.of(vehicule));
        mockMvc.perform(get("/vehicules/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.agenceNom").value("Agence Tunis Centre"))
                .andExpect(jsonPath("$.equipements[0]").value("GPS"));

        when(vehiculeRepository.findByIdAvecEquipements(999L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/vehicules/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());

        VehiculeRequestDTO validReq = new VehiculeRequestDTO(
                "122TU3003", "Toyota", "Yaris", CategorieVehicule.CITADINE, new BigDecimal("110.00"), 1L);
        when(vehiculeRepository.existsByImmatriculation("122TU3003")).thenReturn(false);
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence));
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(inv -> {
            Vehicule saved = inv.getArgument(0);
            saved.setIdVehicule(20L);
            return saved;
        });
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.statut").value("DISPONIBLE"));

        VehiculeRequestDTO invalidReq = new VehiculeRequestDTO(
                "", "Toyota", "Yaris", null, new BigDecimal("-5"), null);
        mockMvc.perform(post("/vehicules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.immatriculation").exists())
                .andExpect(jsonPath("$.categorie").exists())
                .andExpect(jsonPath("$.tarifJournalier").exists())
                .andExpect(jsonPath("$.agenceId").exists());

        when(vehiculeRepository.findByCategorieIn(List.of(CategorieVehicule.BERLINE, CategorieVehicule.SUV)))
                .thenReturn(List.of(vehicule));
        mockMvc.perform(get("/vehicules/recherche/categories/BERLINE,SUV"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5));

        when(vehiculeRepository.findEnMaintenanceLe(LocalDate.of(2026, 6, 1)))
                .thenReturn(List.of(vehicule));
        mockMvc.perform(get("/vehicules/jointure/en-maintenance/2026-06-01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5));

        when(vehiculeRepository.compterParAgence())
                .thenReturn(List.of(new NbVehiculesAgenceDTO("Agence Tunis Centre", 3L)));
        mockMvc.perform(get("/vehicules/jointure/compter-par-agence"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].agenceNom").value("Agence Tunis Centre"))
                .andExpect(jsonPath("$[0].nbVehicules").value(3));
    }
}
