package tn.esprit.digachiahmed4iet4.WebController.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.digachiahmed4iet4.Services.IEquipementService;
import tn.esprit.digachiahmed4iet4.WebController.dto.EquipementDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.EquipementMapper;

import java.util.List;

@RestController
@RequestMapping("equipements")
@RequiredArgsConstructor
public class EquipementRestController {

    private final IEquipementService equipementService;
    private final EquipementMapper equipementMapper;

    @PostMapping("add")
    EquipementDTO create(@RequestBody EquipementDTO dto) {
        return equipementMapper.toDto(equipementService.create(equipementMapper.toEntity(dto)));
    }

    @GetMapping("all")
    List<EquipementDTO> findAll() {
        return equipementMapper.toDtoList(equipementService.findAll());
    }

    @GetMapping("{id}")
    EquipementDTO findById(@PathVariable Long id) {
        return equipementMapper.toDto(equipementService.findById(id));
    }

    @PutMapping("update/{id}")
    EquipementDTO update(@PathVariable Long id, @RequestBody EquipementDTO dto) {
        return equipementMapper.toDto(equipementService.update(id, equipementMapper.toEntity(dto)));
    }

    @DeleteMapping("{id}")
    void deleteById(@PathVariable Long id) {
        equipementService.deleteById(id);
    }
}
