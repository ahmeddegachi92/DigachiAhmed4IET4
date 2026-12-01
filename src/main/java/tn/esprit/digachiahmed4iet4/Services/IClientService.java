package tn.esprit.digachiahmed4iet4.Services;

import tn.esprit.digachiahmed4iet4.Domain.Client;

import java.util.List;

public interface IClientService {

    Client create(Client client);

    Client findById(Long id);

    List<Client> findAll();

    Client update(Long id, Client client);

    void deleteById(Long id);
}
