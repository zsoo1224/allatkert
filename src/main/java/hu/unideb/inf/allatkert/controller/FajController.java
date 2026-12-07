package hu.unideb.inf.allatkert.controller;

import hu.unideb.inf.allatkert.service.FajService;
import hu.unideb.inf.allatkert.service.dto.FajDto;
import hu.unideb.inf.allatkert.service.dto.FajMentesDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Fajok: mindenki olvashatja, csak admin módosíthatja. */
@RestController
@RequestMapping("/api/fajok")
public class FajController {

    private final FajService fajService;

    public FajController(FajService fajService) {
        this.fajService = fajService;
    }

    @GetMapping
    public List<FajDto> findAll() {
        return fajService.findAll();
    }

    @GetMapping("/{id}")
    public FajDto findById(@PathVariable Long id) {
        return fajService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ADMIN')")
    public FajDto letrehoz(@Valid @RequestBody FajMentesDto dto) {
        return fajService.letrehoz(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public FajDto modosit(@PathVariable Long id, @Valid @RequestBody FajMentesDto dto) {
        return fajService.modosit(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ADMIN')")
    public void torol(@PathVariable Long id) {
        fajService.torol(id);
    }
}
