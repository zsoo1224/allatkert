package hu.unideb.inf.allatkert.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FajMentesDto(
        @NotBlank @Size(max = 100) String nev,
        @Size(max = 100) String latinNev,
        @NotBlank @Size(max = 40) String statusz,
        @NotBlank @Size(max = 30) String taplalkozas,
        @Size(max = 1000) String leiras
) {
}
