package tn.esprit.digachiahmed4iet4.WebController.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import tn.esprit.digachiahmed4iet4.Domain.Maintenance;
import tn.esprit.digachiahmed4iet4.Domain.Vehicule;

import java.util.List;

@Mapper(componentModel = "spring")
public interface MaintenanceMapper {

    @Mapping(source = "vehicule.idVehicule", target = "vehiculeId")
    MaintenanceDTO toDto(Maintenance maintenance);

    @Mapping(source = "vehiculeId", target = "vehicule", qualifiedByName = "vehiculeFromId")
    Maintenance toEntity(MaintenanceDTO dto);

    List<MaintenanceDTO> toDtoList(List<Maintenance> maintenances);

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
