package hu.unideb.inf.allatkert.service.dto;

import java.time.LocalDateTime;

public record EtetesDto(
        Long id,
        Long allatId,
        String allatNev,
        String fajNev,
        String takarmany,
        Double mennyisegKg,
        LocalDateTime idopont,
        String megjegyzes,
        Long gondozoId,
        String gondozoNev
) {
}
