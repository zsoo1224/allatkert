package hu.unideb.inf.allatkert.controller;

import hu.unideb.inf.allatkert.service.FelhasznaloService;
import hu.unideb.inf.allatkert.service.dto.FelhasznaloDto;
import hu.unideb.inf.allatkert.service.dto.FelhasznaloMentesDto;
import hu.unideb.inf.allatkert.service.dto.RefDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Felhasználókezelés: kizárólag admin. */
@RestController
@RequestMapping("/api/felhasznalok")
@PreAuthorize("hasAuthority('ADMIN')")
public class FelhasznaloController {

    private final FelhasznaloService felhasznaloService;

    public FelhasznaloController(FelhasznaloService felhasznaloService) {
        this.felhasznaloService = felhasznaloService;
    }

    @GetMapping
    public List<FelhasznaloDto> findAll() {
        return felhasznaloService.findAll();
    }

    @GetMapping("/gondozok")
    public List<RefDto> gondozok() {
        return felhasznaloService.gondozok();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FelhasznaloDto letrehoz(@Valid @RequestBody FelhasznaloMentesDto dto) {
        return felhasznaloService.letrehoz(dto);
    }

    @PutMapping("/{id}")
    public FelhasznaloDto modosit(@PathVariable Long id, @Valid @RequestBody FelhasznaloMentesDto dto) {
        return felhasznaloService.modosit(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void torol(@PathVariable Long id) {
        felhasznaloService.torol(id);
    }
}
