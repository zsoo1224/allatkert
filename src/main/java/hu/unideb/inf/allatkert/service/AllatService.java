package hu.unideb.inf.allatkert.service;

import hu.unideb.inf.allatkert.service.dto.AllatDto;
import hu.unideb.inf.allatkert.service.dto.AllatMentesDto;

import java.util.List;

public interface AllatService {
    List<AllatDto> findAll();
    /** A bejelentkezett gondozó kifutóiban élő állatok */
    List<AllatDto> sajatAllatok();
    AllatDto findById(Long id);
    AllatDto letrehoz(AllatMentesDto dto);
    AllatDto modosit(Long id, AllatMentesDto dto);
    void torol(Long id);
}
