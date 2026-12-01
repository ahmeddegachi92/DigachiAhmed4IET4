package tn.esprit.digachiahmed4iet4.WebController.dto;

import org.mapstruct.Mapper;
import tn.esprit.digachiahmed4iet4.Domain.Agence;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AgenceMapper {
    AgenceDTO toDto(Agence agence);
    Agence toEntity(AgenceDTO dto);
    List<AgenceDTO> toDtoList(List<Agence> agences);
}
