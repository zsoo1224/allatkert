package hu.unideb.inf.allatkert.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CimkeMentesDto(
        @NotBlank @Size(max = 40) String nev,
        @NotBlank @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Hexa színkód kell, pl. #2e7d32") String szin
) {
}
