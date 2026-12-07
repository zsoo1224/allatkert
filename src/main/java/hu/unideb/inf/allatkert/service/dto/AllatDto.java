package hu.unideb.inf.allatkert.service.dto;

import java.time.LocalDate;
import java.util.List;

public record AllatDto(
        Long id,
        String nev,
        String nem,
        LocalDate szuletesiDatum,
        LocalDate erkezesDatum,
        String megjegyzes,
        Long fajId,
        String fajNev,
        Long kifutoId,
        String kifutoNev,
        String zona,
        List<CimkeDto> cimkek
) {
}
