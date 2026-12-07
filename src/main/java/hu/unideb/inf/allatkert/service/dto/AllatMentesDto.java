package hu.unideb.inf.allatkert.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record AllatMentesDto(
        @NotBlank @Size(max = 60) String nev,
        @Size(max = 10) String nem,
        @PastOrPresent LocalDate szuletesiDatum,
        @PastOrPresent LocalDate erkezesDatum,
        @Size(max = 1000) String megjegyzes,
        @NotNull(message = "A faj megadása kötelező") Long fajId,
        @NotNull(message = "A kifutó megadása kötelező") Long kifutoId,
        List<Long> cimkeIdk
) {
}
