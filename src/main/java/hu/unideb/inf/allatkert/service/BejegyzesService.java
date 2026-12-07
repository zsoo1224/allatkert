package hu.unideb.inf.allatkert.service;

import hu.unideb.inf.allatkert.service.dto.BejegyzesDto;
import hu.unideb.inf.allatkert.service.dto.BejegyzesMentesDto;

import java.util.List;

/** Egészségügyi bejegyzések kezelése. */
public interface BejegyzesService {
    /** @param allatId ha nem null, csak az adott állat bejegyzései */
    List<BejegyzesDto> findAll(Long allatId);
    BejegyzesDto letrehoz(BejegyzesMentesDto dto);
    BejegyzesDto modosit(Long id, BejegyzesMentesDto dto);
    void torol(Long id);
}
