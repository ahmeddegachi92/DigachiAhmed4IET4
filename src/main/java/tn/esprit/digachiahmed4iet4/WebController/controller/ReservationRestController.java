package tn.esprit.digachiahmed4iet4.WebController.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import tn.esprit.digachiahmed4iet4.Services.IReservationService;
import tn.esprit.digachiahmed4iet4.WebController.dto.ReservationDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.ReservationMapper;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("reservations")
@RequiredArgsConstructor
public class ReservationRestController {

    private final IReservationService reservationService;
    private final ReservationMapper reservationMapper;

    @PostMapping("add")
    ReservationDTO create(@RequestBody ReservationDTO dto) {
        return reservationMapper.toDto(reservationService.create(reservationMapper.toEntity(dto)));
    }

    @GetMapping("all")
    List<ReservationDTO> findAll() {
        return reservationMapper.toDtoList(reservationService.findAll());
    }

    @GetMapping("client")
    List<ReservationDTO> findByClientNom(@RequestParam String nom) {
        return reservationMapper.toDtoList(reservationService.findByClientNom(nom));
    }

    @GetMapping("periode")
    List<ReservationDTO> findByPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reservationMapper.toDtoList(reservationService.findByPeriode(debut, fin));
    }

    @GetMapping("{id}")
    ReservationDTO findById(@PathVariable Long id) {
        return reservationMapper.toDto(reservationService.findById(id));
    }

    @PutMapping("update/{id}")
    ReservationDTO update(@PathVariable Long id, @RequestBody ReservationDTO dto) {
        return reservationMapper.toDto(reservationService.update(id, reservationMapper.toEntity(dto)));
    }

    @DeleteMapping("{id}")
    void deleteById(@PathVariable Long id) {
        reservationService.deleteById(id);
    }
}
