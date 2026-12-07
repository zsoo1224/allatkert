package hu.unideb.inf.allatkert.service;

import hu.unideb.inf.allatkert.service.dto.CimkeDto;
import hu.unideb.inf.allatkert.service.dto.CimkeMentesDto;

import java.util.List;

public interface CimkeService {
    List<CimkeDto> findAll();
    CimkeDto letrehoz(CimkeMentesDto dto);
    CimkeDto modosit(Long id, CimkeMentesDto dto);
    void torol(Long id);
}
