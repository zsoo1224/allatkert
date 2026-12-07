package hu.unideb.inf.allatkert.service.dto;

import jakarta.validation.constraints.NotBlank;

public record BejelentkezesDto(
        @NotBlank String felhasznalonev,
        @NotBlank String jelszo
) {
}
