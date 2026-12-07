package hu.unideb.inf.allatkert.service.dto;

import java.util.List;

public record KifutoDto(
        Long id,
        String nev,
        String zona,
        Integer kapacitas,
        String eghajlat,
        List<RefDto> gondozok
) {
}
