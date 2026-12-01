package tn.esprit.digachiahmed4iet4.WebController.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.digachiahmed4iet4.Services.IPaiementService;
import tn.esprit.digachiahmed4iet4.WebController.dto.PaiementDTO;
import tn.esprit.digachiahmed4iet4.WebController.dto.PaiementMapper;

import java.util.List;

// Lecture seule : un paiement se gere a travers son Contrat (composition)
@RestController
@RequestMapping("paiements")
@RequiredArgsConstructor
public class PaiementRestController {

    private final IPaiementService paiementService;
    private final PaiementMapper paiementMapper;

    @GetMapping("all")
    List<PaiementDTO> findAll() {
        return paiementMapper.toDtoList(paiementService.findAll());
    }

    @GetMapping("{id}")
    PaiementDTO findById(@PathVariable Long id) {
        return paiementMapper.toDto(paiementService.findById(id));
    }
}
