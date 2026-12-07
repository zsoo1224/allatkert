package hu.unideb.inf.allatkert.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

/**
 * Felhasználó létrehozása / módosítása (csak admin).
 * A jelszó létrehozáskor kötelező, módosításkor üresen hagyva nem változik.
 */
public record FelhasznaloMentesDto(
        @NotBlank @Size(min = 4, max = 20) String felhasznalonev,
        @Size(max = 40) String jelszo,
        @NotBlank @Size(min = 3, max = 100) String nev,
        @NotBlank @Email @Size(max = 100) String email,
        @NotEmpty(message = "Legalább egy jogosultságot meg kell adni") List<String> jogosultsagok
) {
}
