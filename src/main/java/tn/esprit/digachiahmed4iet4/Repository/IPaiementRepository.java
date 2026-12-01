package tn.esprit.digachiahmed4iet4.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.digachiahmed4iet4.Domain.Paiement;

public interface IPaiementRepository extends JpaRepository<Paiement, Long> {
}
