package hu.unideb.inf.allatkert.service.dto;

public record FajDto(
        Long id,
        String nev,
        String latinNev,
        String statusz,
        String taplalkozas,
        String leiras
) {
}
