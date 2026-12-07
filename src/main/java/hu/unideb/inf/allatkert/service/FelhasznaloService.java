package hu.unideb.inf.allatkert.service;

import hu.unideb.inf.allatkert.service.dto.FelhasznaloDto;
import hu.unideb.inf.allatkert.service.dto.FelhasznaloMentesDto;
import hu.unideb.inf.allatkert.service.dto.RefDto;

import java.util.List;

public interface FelhasznaloService {
    List<FelhasznaloDto> findAll();
    /** GONDOZO jogosultságú felhasználók (a kifutó-beosztáshoz) */
    List<RefDto> gondozok();
    FelhasznaloDto letrehoz(FelhasznaloMentesDto dto);
    FelhasznaloDto modosit(Long id, FelhasznaloMentesDto dto);
    void torol(Long id);
}
