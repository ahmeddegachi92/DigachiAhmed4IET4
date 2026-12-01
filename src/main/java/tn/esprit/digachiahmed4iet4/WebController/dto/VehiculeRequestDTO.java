package tn.esprit.digachiahmed4iet4.WebController.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import tn.esprit.digachiahmed4iet4.Domain.CategorieVehicule;

import java.math.BigDecimal;

public record VehiculeRequestDTO(
        @NotBlank(message = "L'immatriculation est obligatoire")
        @Pattern(regexp = "\\d{3}TU\\d{4}", message = "Le format attendu est 120TU1001")
        String immatriculation,

        @NotBlank(message = "La marque est obligatoire")
        @Size(max = 30, message = "La marque ne peut depasser 30 caracteres")
        String marque,

        @NotBlank(message = "Le modele est obligatoire")
        @Size(max = 30, message = "Le modele ne peut depasser 30 caracteres")
        String modele,

        @NotNull(message = "La categorie est obligatoire")
        CategorieVehicule categorie,

        @NotNull(message = "Le tarif journalier est obligatoire")
        @Positive(message = "Le tarif journalier doit etre strictement positif")
        BigDecimal tarifJournalier,

        @NotNull(message = "L'agence est obligatoire")
        Long agenceId
) { }
