package tn.esprit.digachiahmed4iet4.WebController.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.digachiahmed4iet4.Services.IClientService;
import tn.esprit.digachiahmed4iet4.WebController.dto.ClientDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.ClientMapper;

import java.util.List;

@RestController
@RequestMapping("clients")
@RequiredArgsConstructor
public class ClientRestController {

    private final IClientService clientService;
    private final ClientMapper clientMapper;

    @PostMapping("add")
    ClientDTO create(@RequestBody ClientDTO dto) {
        return clientMapper.toDto(clientService.create(clientMapper.toEntity(dto)));
    }

    @GetMapping("all")
    List<ClientDTO> findAll() {
        return clientMapper.toDtoList(clientService.findAll());
    }

    @GetMapping("{id}")
    ClientDTO findById(@PathVariable Long id) {
        return clientMapper.toDto(clientService.findById(id));
    }

    @PutMapping("update/{id}")
    ClientDTO update(@PathVariable Long id, @RequestBody ClientDTO dto) {
        return clientMapper.toDto(clientService.update(id, clientMapper.toEntity(dto)));
    }

    @DeleteMapping("{id}")
    void deleteById(@PathVariable Long id) {
        clientService.deleteById(id);
    }
}
