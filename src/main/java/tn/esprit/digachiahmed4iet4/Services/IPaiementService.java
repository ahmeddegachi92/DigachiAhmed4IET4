package tn.esprit.digachiahmed4iet4.Services;

import tn.esprit.digachiahmed4iet4.Domain.Paiement;

import java.util.List;

public interface IPaiementService {

    Paiement findById(Long id);

    List<Paiement> findAll();
}
