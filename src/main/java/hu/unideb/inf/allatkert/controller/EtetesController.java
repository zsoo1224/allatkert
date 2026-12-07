package hu.unideb.inf.allatkert.controller;

import hu.unideb.inf.allatkert.service.EtetesService;
import hu.unideb.inf.allatkert.service.dto.EtetesDto;
import hu.unideb.inf.allatkert.service.dto.EtetesMentesDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Etetési napló: mindenki olvashatja, gondozó és admin rögzíthet.
 * A "csak saját kifutó / csak saját bejegyzés" szabályt az EtetesService ellenőrzi.
 */
@RestController
@RequestMapping("/api/etetesek")
public class EtetesController {

    private final EtetesService etetesService;

    public EtetesController(EtetesService etetesService) {
        this.etetesService = etetesService;
    }

    @GetMapping
    public List<EtetesDto> findAll(@RequestParam(required = false) Long allatId) {
        return etetesService.findAll(allatId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'GONDOZO')")
    public EtetesDto letrehoz(@Valid @RequestBody EtetesMentesDto dto) {
        return etetesService.letrehoz(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'GONDOZO')")
    public EtetesDto modosit(@PathVariable Long id, @Valid @RequestBody EtetesMentesDto dto) {
        return etetesService.modosit(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyAuthority('ADMIN', 'GONDOZO')")
    public void torol(@PathVariable Long id) {
        etetesService.torol(id);
    }
}
