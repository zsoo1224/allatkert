package hu.unideb.inf.allatkert.controller;

import hu.unideb.inf.allatkert.service.AllatService;
import hu.unideb.inf.allatkert.service.dto.AllatDto;
import hu.unideb.inf.allatkert.service.dto.AllatMentesDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Állatok: mindenki olvashatja, csak admin módosíthatja. */
@RestController
@RequestMapping("/api/allatok")
public class AllatController {

    private final AllatService allatService;

    public AllatController(AllatService allatService) {
        this.allatService = allatService;
    }

    /** ?sajat=true esetén csak a bejelentkezett gondozó kifutóiban élő állatok */
    @GetMapping
    public List<AllatDto> findAll(@RequestParam(defaultValue = "false") boolean sajat) {
        return sajat ? allatService.sajatAllatok() : allatService.findAll();
    }

    @GetMapping("/{id}")
    public AllatDto findById(@PathVariable Long id) {
        return allatService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ADMIN')")
    public AllatDto letrehoz(@Valid @RequestBody AllatMentesDto dto) {
        return allatService.letrehoz(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public AllatDto modosit(@PathVariable Long id, @Valid @RequestBody AllatMentesDto dto) {
        return allatService.modosit(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ADMIN')")
    public void torol(@PathVariable Long id) {
        allatService.torol(id);
    }
}
