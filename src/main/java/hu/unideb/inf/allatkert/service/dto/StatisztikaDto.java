package hu.unideb.inf.allatkert.service.dto;

import java.util.List;

/** Az áttekintő (dashboard) oldal adatai. */
public record StatisztikaDto(
        long allatokSzama,
        long fajokSzama,
        long kifutokSzama,
        long maiEtetesek,
        List<ZonaStatDto> zonak,
        List<BejegyzesDto> kozelgoVizsgalatok,
        List<EtetesDto> legutobbiEtetesek
) {
    public record ZonaStatDto(String zona, long allatok) {
    }
}
