package tn.esprit.digachiahmed4iet4.WebController.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.digachiahmed4iet4.Services.IAgenceService;
import tn.esprit.digachiahmed4iet4.WebController.dto.AgenceDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.AgenceMapper;

import java.util.List;

@RestController
@RequestMapping("agences")
@RequiredArgsConstructor
public class AgenceRestController {

    private final IAgenceService agenceService;
    private final AgenceMapper agenceMapper;

    @PostMapping("add")
    AgenceDTO create(@RequestBody AgenceDTO dto) {
        return agenceMapper.toDto(agenceService.create(agenceMapper.toEntity(dto)));
    }

    @GetMapping("all")
    List<AgenceDTO> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    @GetMapping("{id}")
    AgenceDTO findById(@PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    @PutMapping("update/{id}")
    AgenceDTO update(@PathVariable Long id, @RequestBody AgenceDTO dto) {
        return agenceMapper.toDto(agenceService.update(id, agenceMapper.toEntity(dto)));
    }

    @DeleteMapping("{id}")
    void deleteById(@PathVariable Long id) {
        agenceService.deleteById(id);
    }
}
