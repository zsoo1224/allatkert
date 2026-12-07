package hu.unideb.inf.allatkert.controller;

import hu.unideb.inf.allatkert.service.dto.BejelentkezesDto;
import hu.unideb.inf.allatkert.service.dto.BejelentkezesValaszDto;
import hu.unideb.inf.allatkert.service.dto.FelhasznaloDto;
import hu.unideb.inf.allatkert.service.impl.AuthenticationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
public class AuthController {

    private final AuthenticationService authService;

    public AuthController(AuthenticationService authService) {
        this.authService = authService;
    }

    /** Nyilvános végpont: token igénylése felhasználónévvel és jelszóval. */
    @PostMapping("/auth/bejelentkezes")
    public BejelentkezesValaszDto bejelentkezes(@Valid @RequestBody BejelentkezesDto dto) {
        return authService.bejelentkezes(dto);
    }

    /** A bejelentkezett felhasználó adatai (a frontend ezzel ellenőrzi a tokent). */
    @GetMapping("/api/en")
    public FelhasznaloDto en() {
        return authService.en();
    }
}
