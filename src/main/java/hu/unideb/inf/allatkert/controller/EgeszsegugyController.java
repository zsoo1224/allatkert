package hu.unideb.inf.allatkert.controller;

import hu.unideb.inf.allatkert.service.BejegyzesService;
import hu.unideb.inf.allatkert.service.dto.BejegyzesDto;
import hu.unideb.inf.allatkert.service.dto.BejegyzesMentesDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Egészségügyi napló: mindenki olvashatja, állatorvos és admin rögzíthet.
 * A "csak saját bejegyzés" szabályt a BejegyzesService ellenőrzi.
 */
@RestController
@RequestMapping("/api/egeszsegugy")
public class EgeszsegugyController {

    private final BejegyzesService bejegyzesService;

    public EgeszsegugyController(BejegyzesService bejegyzesService) {
        this.bejegyzesService = bejegyzesService;
    }

    @GetMapping
    public List<BejegyzesDto> findAll(@RequestParam(required = false) Long allatId) {
        return bejegyzesService.findAll(allatId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ALLATORVOS')")
    public BejegyzesDto letrehoz(@Valid @RequestBody BejegyzesMentesDto dto) {
        return bejegyzesService.letrehoz(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ALLATORVOS')")
    public BejegyzesDto modosit(@PathVariable Long id, @Valid @RequestBody BejegyzesMentesDto dto) {
        return bejegyzesService.modosit(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'ALLATORVOS')")
    public void torol(@PathVariable Long id) {
        bejegyzesService.torol(id);
    }
}
