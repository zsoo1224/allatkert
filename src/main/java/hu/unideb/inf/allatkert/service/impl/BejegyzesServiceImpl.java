package hu.unideb.inf.allatkert.service.impl;

import hu.unideb.inf.allatkert.data.entity.AllatEntity;
import hu.unideb.inf.allatkert.data.entity.EgeszsegugyiBejegyzesEntity;
import hu.unideb.inf.allatkert.data.entity.FelhasznaloEntity;
import hu.unideb.inf.allatkert.data.repository.AllatRepository;
import hu.unideb.inf.allatkert.data.repository.EgeszsegugyiBejegyzesRepository;
import hu.unideb.inf.allatkert.data.repository.FelhasznaloRepository;
import hu.unideb.inf.allatkert.service.BejegyzesService;
import hu.unideb.inf.allatkert.service.BejelentkezettFelhasznalo;
import hu.unideb.inf.allatkert.service.dto.BejegyzesDto;
import hu.unideb.inf.allatkert.service.dto.BejegyzesMentesDto;
import hu.unideb.inf.allatkert.service.exception.HibasKeresException;
import hu.unideb.inf.allatkert.service.exception.NemTalalhatoException;
import hu.unideb.inf.allatkert.service.mapper.BejegyzesMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Egészségügyi napló.
 * Bejegyzést állatorvos vagy admin rögzíthet; módosítani / törölni csak a rögzítő állatorvos vagy admin tud.
 */
@Service
@Transactional(readOnly = true)
public class BejegyzesServiceImpl implements BejegyzesService {

    private final EgeszsegugyiBejegyzesRepository bejegyzesRepo;
    private final AllatRepository allatRepo;
    private final FelhasznaloRepository felhRepo;
    private final BejegyzesMapper mapper;
    private final BejelentkezettFelhasznalo bejelentkezett;

    public BejegyzesServiceImpl(EgeszsegugyiBejegyzesRepository bejegyzesRepo, AllatRepository allatRepo,
                                FelhasznaloRepository felhRepo, BejegyzesMapper mapper,
                                BejelentkezettFelhasznalo bejelentkezett) {
        this.bejegyzesRepo = bejegyzesRepo;
        this.allatRepo = allatRepo;
        this.felhRepo = felhRepo;
        this.mapper = mapper;
        this.bejelentkezett = bejelentkezett;
    }

    @Override
    public List<BejegyzesDto> findAll(Long allatId) {
        if (allatId != null) {
            return mapper.toDtos(bejegyzesRepo.findAllByAllat_IdOrderByDatumDescIdDesc(allatId));
        }
        return mapper.toDtos(bejegyzesRepo.findAllByOrderByDatumDescIdDesc());
    }

    @Override
    @Transactional
    public BejegyzesDto letrehoz(BejegyzesMentesDto dto) {
        datumEllenorzes(dto);
        FelhasznaloEntity felh = bejelentkezett.get();

        EgeszsegugyiBejegyzesEntity e = new EgeszsegugyiBejegyzesEntity();
        mapper.frissit(dto, e);
        e.setAllat(allatKeres(dto.allatId()));
        e.setAllatorvos(felhRepo.getReferenceById(felh.getId()));
        return mapper.toDto(bejegyzesRepo.save(e));
    }

    @Override
    @Transactional
    public BejegyzesDto modosit(Long id, BejegyzesMentesDto dto) {
        datumEllenorzes(dto);
        EgeszsegugyiBejegyzesEntity e = keres(id);
        tulajdonosEllenorzes(e);

        mapper.frissit(dto, e);
        e.setAllat(allatKeres(dto.allatId()));
        return mapper.toDto(bejegyzesRepo.save(e));
    }

    @Override
    @Transactional
    public void torol(Long id) {
        EgeszsegugyiBejegyzesEntity e = keres(id);
        tulajdonosEllenorzes(e);
        bejegyzesRepo.delete(e);
    }

    private void datumEllenorzes(BejegyzesMentesDto dto) {
        if (dto.kovetkezoVizsgalat() != null && dto.kovetkezoVizsgalat().isBefore(dto.datum())) {
            throw new HibasKeresException("A következő vizsgálat nem lehet a bejegyzés dátuma előtt.");
        }
    }

    private void tulajdonosEllenorzes(EgeszsegugyiBejegyzesEntity e) {
        if (!bejelentkezett.admin() && !e.getAllatorvos().getId().equals(bejelentkezett.id())) {
            throw new AccessDeniedException("Csak a saját magad által rögzített bejegyzést módosíthatod vagy törölheted.");
        }
    }

    private AllatEntity allatKeres(Long id) {
        return allatRepo.findById(id).orElseThrow(() -> new NemTalalhatoException("állat", id));
    }

    private EgeszsegugyiBejegyzesEntity keres(Long id) {
        return bejegyzesRepo.findById(id).orElseThrow(() -> new NemTalalhatoException("bejegyzés", id));
    }
}
