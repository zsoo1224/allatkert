package hu.unideb.inf.allatkert.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/** Az etetést végző gondozót a szerver a bejelentkezett felhasználóból állítja be. */
public record EtetesMentesDto(
        @NotNull(message = "Az állat megadása kötelező") Long allatId,
        @NotBlank @Size(max = 100) String takarmany,
        @NotNull @Positive Double mennyisegKg,
        LocalDateTime idopont,
        @Size(max = 500) String megjegyzes
) {
}
