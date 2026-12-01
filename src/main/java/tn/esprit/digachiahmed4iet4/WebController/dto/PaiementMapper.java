package tn.esprit.digachiahmed4iet4.WebController.dto;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import tn.esprit.digachiahmed4iet4.Domain.Contrat;
import tn.esprit.digachiahmed4iet4.Domain.Paiement;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PaiementMapper {

    @Mapping(source = "contrat.idContrat", target = "contratId")
    PaiementDTO toDto(Paiement paiement);

    @Mapping(source = "contratId", target = "contrat", qualifiedByName = "contratFromId")
    Paiement toEntity(PaiementDTO dto);

    List<PaiementDTO> toDtoList(List<Paiement> paiements);

    @Named("contratFromId")
    default Contrat contratFromId(Long id) {
        if (id == null) {
            return null;
        }
        Contrat c = new Contrat();
        c.setIdContrat(id);
        return c;
    }
}
