package tn.esprit.digachiahmed4iet4.WebController.dto;

import org.mapstruct.Mapper;
import tn.esprit.digachiahmed4iet4.Domain.Equipement;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EquipementMapper {
    EquipementDTO toDto(Equipement equipement);
    Equipement toEntity(EquipementDTO dto);
    List<EquipementDTO> toDtoList(List<Equipement> equipements);
}
