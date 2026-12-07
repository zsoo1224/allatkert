package hu.unideb.inf.allatkert.controller;

import hu.unideb.inf.allatkert.service.KifutoService;
import hu.unideb.inf.allatkert.service.dto.KifutoDto;
import hu.unideb.inf.allatkert.service.dto.KifutoMentesDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Kifutók és gondozói beosztás: mindenki olvashatja, csak admin módosíthatja. */
@RestController
@RequestMapping("/api/kifutok")
public class KifutoController {

    private final KifutoService kifutoService;

    public KifutoController(KifutoService kifutoService) {
        this.kifutoService = kifutoService;
    }

    @GetMapping
    public List<KifutoDto> findAll() {
        return kifutoService.findAll();
    }

    @GetMapping("/{id}")
    public KifutoDto findById(@PathVariable Long id) {
        return kifutoService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ADMIN')")
    public KifutoDto letrehoz(@Valid @RequestBody KifutoMentesDto dto) {
        return kifutoService.letrehoz(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public KifutoDto modosit(@PathVariable Long id, @Valid @RequestBody KifutoMentesDto dto) {
        return kifutoService.modosit(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ADMIN')")
    public void torol(@PathVariable Long id) {
        kifutoService.torol(id);
    }
}
