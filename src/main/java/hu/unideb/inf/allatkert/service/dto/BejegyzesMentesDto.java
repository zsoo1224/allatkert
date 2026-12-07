package hu.unideb.inf.allatkert.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Egészségügyi bejegyzés mentése. Az állatorvost a szerver a bejelentkezett felhasználóból állítja be. */
public record BejegyzesMentesDto(
        @NotNull(message = "Az állat megadása kötelező") Long allatId,
        @NotNull @PastOrPresent LocalDate datum,
        @NotBlank @Size(max = 200) String diagnozis,
        @Size(max = 1000) String kezeles,
        LocalDate kovetkezoVizsgalat
) {
}
