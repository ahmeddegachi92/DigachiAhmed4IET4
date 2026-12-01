package tn.esprit.digachiahmed4iet4.WebController.dto;

import org.mapstruct.Mapper;
import tn.esprit.digachiahmed4iet4.Domain.Client;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientMapper {
    ClientDTO toDto(Client client);
    Client toEntity(ClientDTO dto);
    List<ClientDTO> toDtoList(List<Client> clients);
}
