package tn.esprit.digachiahmed4iet4.WebController.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import tn.esprit.digachiahmed4iet4.Domain.Contrat;
import tn.esprit.digachiahmed4iet4.Domain.Reservation;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ContratMapper {

    @Mapping(source = "reservation.idReservation", target = "reservationId")
    ContratDTO toDto(Contrat contrat);

    @Mapping(source = "reservationId", target = "reservation", qualifiedByName = "reservationFromId")
    Contrat toEntity(ContratDTO dto);

    List<ContratDTO> toDtoList(List<Contrat> contrats);

    @Named("reservationFromId")
    default Reservation reservationFromId(Long id) {
        if (id == null) {
            return null;
        }
        Reservation r = new Reservation();
        r.setIdReservation(id);
        return r;
    }
}
