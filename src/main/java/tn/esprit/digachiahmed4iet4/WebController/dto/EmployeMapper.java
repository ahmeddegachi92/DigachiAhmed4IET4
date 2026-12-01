package tn.esprit.digachiahmed4iet4.WebController.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import tn.esprit.digachiahmed4iet4.Domain.Agence;
import tn.esprit.digachiahmed4iet4.Domain.Employe;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeMapper {

    @Mapping(source = "agence.idAgence", target = "agenceId")
    EmployeDTO toDto(Employe employe);

    @Mapping(source = "agenceId", target = "agence", qualifiedByName = "agenceFromId")
    Employe toEntity(EmployeDTO dto);

    List<EmployeDTO> toDtoList(List<Employe> employes);

    @Named("agenceFromId")
    default Agence agenceFromId(Long id) {
        if (id == null) {
            return null;
        }
        Agence a = new Agence();
        a.setIdAgence(id);
        return a;
    }
}
