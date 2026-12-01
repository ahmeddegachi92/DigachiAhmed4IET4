package tn.esprit.digachiahmed4iet4.WebController.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.digachiahmed4iet4.Services.IEmployeService;
import tn.esprit.digachiahmed4iet4.WebController.dto.EmployeDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.EmployeMapper;

import java.util.List;

@RestController
@RequestMapping("employes")
@RequiredArgsConstructor
public class EmployeRestController {

    private final IEmployeService employeService;
    private final EmployeMapper employeMapper;

    @PostMapping("add")
    EmployeDTO create(@RequestBody EmployeDTO dto) {
        return employeMapper.toDto(employeService.create(employeMapper.toEntity(dto)));
    }

    @GetMapping("all")
    List<EmployeDTO> findAll() {
        return employeMapper.toDtoList(employeService.findAll());
    }

    @GetMapping("{id}")
    EmployeDTO findById(@PathVariable Long id) {
        return employeMapper.toDto(employeService.findById(id));
    }

    @PutMapping("update/{id}")
    EmployeDTO update(@PathVariable Long id, @RequestBody EmployeDTO dto) {
        return employeMapper.toDto(employeService.update(id, employeMapper.toEntity(dto)));
    }

    @DeleteMapping("{id}")
    void deleteById(@PathVariable Long id) {
        employeService.deleteById(id);
    }
}
