package tn.esprit.digachiahmed4iet4.WebController.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.digachiahmed4iet4.Services.IContratService;
import tn.esprit.digachiahmed4iet4.WebController.dto.ContratDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.ContratMapper;

import java.util.List;

@RestController
@RequestMapping("contrats")
@RequiredArgsConstructor
public class ContratRestController {

    private final IContratService contratService;
    private final ContratMapper contratMapper;

    @PostMapping("add")
    ContratDTO create(@RequestBody ContratDTO dto) {
        return contratMapper.toDto(contratService.create(contratMapper.toEntity(dto)));
    }

    @GetMapping("all")
    List<ContratDTO> findAll() {
        return contratMapper.toDtoList(contratService.findAll());
    }

    @GetMapping("{id}")
    ContratDTO findById(@PathVariable Long id) {
        return contratMapper.toDto(contratService.findById(id));
    }

    @PutMapping("update/{id}")
    ContratDTO update(@PathVariable Long id, @RequestBody ContratDTO dto) {
        return contratMapper.toDto(contratService.update(id, contratMapper.toEntity(dto)));
    }

    @DeleteMapping("{id}")
    void deleteById(@PathVariable Long id) {
        contratService.deleteById(id);
    }
}
