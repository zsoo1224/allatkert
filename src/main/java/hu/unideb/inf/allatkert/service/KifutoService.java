package hu.unideb.inf.allatkert.service;

import hu.unideb.inf.allatkert.service.dto.KifutoDto;
import hu.unideb.inf.allatkert.service.dto.KifutoMentesDto;

import java.util.List;

public interface KifutoService {
    List<KifutoDto> findAll();
    KifutoDto findById(Long id);
    KifutoDto letrehoz(KifutoMentesDto dto);
    KifutoDto modosit(Long id, KifutoMentesDto dto);
    void torol(Long id);
}
