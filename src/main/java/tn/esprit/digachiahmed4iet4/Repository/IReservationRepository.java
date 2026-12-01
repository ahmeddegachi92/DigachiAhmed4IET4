package tn.esprit.digachiahmed4iet4.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.digachiahmed4iet4.Domain.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("SELECT r FROM Reservation r WHERE LOWER(r.client.nom) = LOWER(:nom)")
    List<Reservation> findByClientNom(@Param("nom") String nom);

    @Query("SELECT r FROM Reservation r WHERE r.dateDebut >= :debut AND r.dateFin <= :fin")
    List<Reservation> findByPeriode(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
