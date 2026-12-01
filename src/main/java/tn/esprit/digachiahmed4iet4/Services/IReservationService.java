package tn.esprit.digachiahmed4iet4.Services;

import tn.esprit.digachiahmed4iet4.Domain.Reservation;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {

    Reservation create(Reservation reservation);

    Reservation findById(Long id);

    List<Reservation> findAll();

    List<Reservation> findByClientNom(String nom);

    List<Reservation> findByPeriode(LocalDate debut, LocalDate fin);

    Reservation update(Long id, Reservation reservation);

    void deleteById(Long id);
}
