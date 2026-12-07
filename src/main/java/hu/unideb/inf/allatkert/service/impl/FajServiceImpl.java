package hu.unideb.inf.allatkert.service.impl;

import hu.unideb.inf.allatkert.data.entity.FajEntity;
import hu.unideb.inf.allatkert.data.repository.AllatRepository;
import hu.unideb.inf.allatkert.data.repository.FajRepository;
import hu.unideb.inf.allatkert.service.FajService;
import hu.unideb.inf.allatkert.service.dto.FajDto;
import hu.unideb.inf.allatkert.service.dto.FajMentesDto;
import hu.unideb.inf.allatkert.service.exception.HibasKeresException;
import hu.unideb.inf.allatkert.service.exception.NemTalalhatoException;
import hu.unideb.inf.allatkert.service.mapper.FajMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class FajServiceImpl implements FajService {

    private final FajRepository fajRepo;
    private final AllatRepository allatRepo;
    private final FajMapper mapper;

    public FajServiceImpl(FajRepository fajRepo, AllatRepository allatRepo, FajMapper mapper) {
        this.fajRepo = fajRepo;
        this.allatRepo = allatRepo;
        this.mapper = mapper;
    }

    @Override
    public List<FajDto> findAll() {
        return mapper.toDtos(fajRepo.findAllByOrderByNev());
    }

    @Override
    public FajDto findById(Long id) {
        return mapper.toDto(keres(id));
    }

    @Override
    @Transactional
    public FajDto letrehoz(FajMentesDto dto) {
        FajEntity e = new FajEntity();
        mapper.frissit(dto, e);
        return mapper.toDto(fajRepo.saveAndFlush(e));
    }

    @Override
    @Transactional
    public FajDto modosit(Long id, FajMentesDto dto) {
        FajEntity e = keres(id);
        mapper.frissit(dto, e);
        return mapper.toDto(fajRepo.saveAndFlush(e));
    }

    @Override
    @Transactional
    public void torol(Long id) {
        FajEntity e = keres(id);
        if (allatRepo.existsByFaj_Id(id)) {
            throw new HibasKeresException("A faj nem törölhető, mert tartoznak hozzá állatok.");
        }
        fajRepo.delete(e);
    }

    private FajEntity keres(Long id) {
        return fajRepo.findById(id).orElseThrow(() -> new NemTalalhatoException("faj", id));
    }
}
