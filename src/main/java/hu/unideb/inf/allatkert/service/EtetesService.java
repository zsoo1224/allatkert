package hu.unideb.inf.allatkert.service;

import hu.unideb.inf.allatkert.service.dto.EtetesDto;
import hu.unideb.inf.allatkert.service.dto.EtetesMentesDto;

import java.util.List;

public interface EtetesService {
    /** @param allatId ha nem null, csak az adott állat etetései */
    List<EtetesDto> findAll(Long allatId);
    EtetesDto letrehoz(EtetesMentesDto dto);
    EtetesDto modosit(Long id, EtetesMentesDto dto);
    void torol(Long id);
}
