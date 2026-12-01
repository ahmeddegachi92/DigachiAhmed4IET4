package tn.esprit.digachiahmed4iet4.WebController.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import tn.esprit.digachiahmed4iet4.Domain.Client;
import tn.esprit.digachiahmed4iet4.Domain.Reservation;
import tn.esprit.digachiahmed4iet4.Domain.Vehicule;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReservationMapper {

    @Mapping(source = "client.idClient", target = "clientId")
    @Mapping(source = "vehicule.idVehicule", target = "vehiculeId")
    ReservationDTO toDto(Reservation reservation);

    @Mapping(source = "clientId", target = "client", qualifiedByName = "clientFromId")
    @Mapping(source = "vehiculeId", target = "vehicule", qualifiedByName = "vehiculeFromId")
    Reservation toEntity(ReservationDTO dto);

    List<ReservationDTO> toDtoList(List<Reservation> reservations);

    @Named("clientFromId")
    default Client clientFromId(Long id) {
        if (id == null) {
            return null;
        }
        Client c = new Client();
        c.setIdClient(id);
        return c;
    }

    @Named("vehiculeFromId")
    default Vehicule vehiculeFromId(Long id) {
        if (id == null) {
            return null;
        }
        Vehicule v = new Vehicule();
        v.setIdVehicule(id);
        return v;
    }
}
