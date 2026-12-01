package tn.esprit.digachiahmed4iet4.WebController.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.digachiahmed4iet4.Services.IMaintenanceService;
import tn.esprit.digachiahmed4iet4.WebController.dto.MaintenanceDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.MaintenanceMapper;

import java.util.List;

@RestController
@RequestMapping("maintenances")
@RequiredArgsConstructor
public class MaintenanceRestController {

    private final IMaintenanceService maintenanceService;
    private final MaintenanceMapper maintenanceMapper;

    @PostMapping("add")
    MaintenanceDTO create(@RequestBody MaintenanceDTO dto) {
        return maintenanceMapper.toDto(maintenanceService.create(maintenanceMapper.toEntity(dto)));
    }

    @GetMapping("all")
    List<MaintenanceDTO> findAll() {
        return maintenanceMapper.toDtoList(maintenanceService.findAll());
    }

    @GetMapping("{id}")
    MaintenanceDTO findById(@PathVariable Long id) {
        return maintenanceMapper.toDto(maintenanceService.findById(id));
    }

    @PutMapping("update/{id}")
    MaintenanceDTO update(@PathVariable Long id, @RequestBody MaintenanceDTO dto) {
        return maintenanceMapper.toDto(maintenanceService.update(id, maintenanceMapper.toEntity(dto)));
    }

    @DeleteMapping("{id}")
    void deleteById(@PathVariable Long id) {
        maintenanceService.deleteById(id);
    }
}
