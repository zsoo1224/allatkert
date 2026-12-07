package hu.unideb.inf.allatkert.service;

import hu.unideb.inf.allatkert.service.dto.FajDto;
import hu.unideb.inf.allatkert.service.dto.FajMentesDto;

import java.util.List;

public interface FajService {
    List<FajDto> findAll();
    FajDto findById(Long id);
    FajDto letrehoz(FajMentesDto dto);
    FajDto modosit(Long id, FajMentesDto dto);
    void torol(Long id);
}
