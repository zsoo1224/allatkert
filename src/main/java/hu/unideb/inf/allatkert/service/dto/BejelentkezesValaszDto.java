package hu.unideb.inf.allatkert.service.dto;

/** Sikeres bejelentkezés után: a JWT token és a bejelentkezett felhasználó adatai. */
public record BejelentkezesValaszDto(
        String token,
        FelhasznaloDto felhasznalo
) {
}
