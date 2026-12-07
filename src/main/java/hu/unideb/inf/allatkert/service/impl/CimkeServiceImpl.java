package hu.unideb.inf.allatkert.service.impl;

import hu.unideb.inf.allatkert.data.entity.AllatEntity;
import hu.unideb.inf.allatkert.data.entity.CimkeEntity;
import hu.unideb.inf.allatkert.data.repository.AllatRepository;
import hu.unideb.inf.allatkert.data.repository.CimkeRepository;
import hu.unideb.inf.allatkert.service.CimkeService;
import hu.unideb.inf.allatkert.service.dto.CimkeDto;
import hu.unideb.inf.allatkert.service.dto.CimkeMentesDto;
import hu.unideb.inf.allatkert.service.exception.NemTalalhatoException;
import hu.unideb.inf.allatkert.service.mapper.CimkeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CimkeServiceImpl implements CimkeService {

    private final CimkeRepository cimkeRepo;
    private final AllatRepository allatRepo;
    private final CimkeMapper mapper;

    public CimkeServiceImpl(CimkeRepository cimkeRepo, AllatRepository allatRepo, CimkeMapper mapper) {
        this.cimkeRepo = cimkeRepo;
        this.allatRepo = allatRepo;
        this.mapper = mapper;
    }

    @Override
    public List<CimkeDto> findAll() {
        return mapper.toDtos(cimkeRepo.findAllByOrderByNev());
    }

    @Override
    @Transactional
    public CimkeDto letrehoz(CimkeMentesDto dto) {
        CimkeEntity e = new CimkeEntity();
        mapper.frissit(dto, e);
        return mapper.toDto(cimkeRepo.saveAndFlush(e));
    }

    @Override
    @Transactional
    public CimkeDto modosit(Long id, CimkeMentesDto dto) {
        CimkeEntity e = keres(id);
        mapper.frissit(dto, e);
        return mapper.toDto(cimkeRepo.saveAndFlush(e));
    }

    @Override
    @Transactional
    public void torol(Long id) {
        CimkeEntity e = keres(id);
        // Előbb levesszük a címkét az összes állatról (ALLAT_CIMKE kapcsolótábla)
        for (AllatEntity a : allatRepo.findAllByCimkek_Id(id)) {
            a.getCimkek().removeIf(c -> c.getId().equals(id));
        }
        cimkeRepo.delete(e);
    }

    private CimkeEntity keres(Long id) {
        return cimkeRepo.findById(id).orElseThrow(() -> new NemTalalhatoException("címke", id));
    }
}
