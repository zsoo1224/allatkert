package hu.unideb.inf.allatkert.service.dto;

import java.time.LocalDate;

/** Egészségügyi bejegyzés megjelenítése. */
public record BejegyzesDto(
        Long id,
        Long allatId,
        String allatNev,
        LocalDate datum,
        String diagnozis,
        String kezeles,
        LocalDate kovetkezoVizsgalat,
        Long allatorvosId,
        String allatorvosNev
) {
}
