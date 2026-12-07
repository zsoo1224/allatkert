package hu.unideb.inf.allatkert.service.dto;

import java.util.List;

/** Felhasználó megjelenítése – jelszó nélkül. */
public record FelhasznaloDto(
        Long id,
        String felhasznalonev,
        String nev,
        String email,
        List<String> jogosultsagok
) {
}
