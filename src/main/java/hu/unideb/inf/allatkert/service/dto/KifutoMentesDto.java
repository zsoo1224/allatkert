package hu.unideb.inf.allatkert.service.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record KifutoMentesDto(
        @NotBlank @Size(max = 100) String nev,
        @NotBlank @Size(max = 50) String zona,
        @NotNull @Min(1) @Max(500) Integer kapacitas,
        @Size(max = 30) String eghajlat,
        List<Long> gondozoIdk
) {
}
