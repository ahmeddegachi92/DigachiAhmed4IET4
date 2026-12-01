package tn.esprit.digachiahmed4iet4.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.digachiahmed4iet4.Domain.Employe;

public interface IEmployeRepository extends JpaRepository<Employe, Long> {
}
