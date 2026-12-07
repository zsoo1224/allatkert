package hu.unideb.inf.allatkert.controller;

import hu.unideb.inf.allatkert.service.CimkeService;
import hu.unideb.inf.allatkert.service.dto.CimkeDto;
import hu.unideb.inf.allatkert.service.dto.CimkeMentesDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Címkék: mindenki olvashatja, csak admin módosíthatja. */
@RestController
@RequestMapping("/api/cimkek")
public class CimkeController {

    private final CimkeService cimkeService;

    public CimkeController(CimkeService cimkeService) {
        this.cimkeService = cimkeService;
    }

    @GetMapping
    public List<CimkeDto> findAll() {
        return cimkeService.findAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ADMIN')")
    public CimkeDto letrehoz(@Valid @RequestBody CimkeMentesDto dto) {
        return cimkeService.letrehoz(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public CimkeDto modosit(@PathVariable Long id, @Valid @RequestBody CimkeMentesDto dto) {
        return cimkeService.modosit(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ADMIN')")
    public void torol(@PathVariable Long id) {
        cimkeService.torol(id);
    }
}
