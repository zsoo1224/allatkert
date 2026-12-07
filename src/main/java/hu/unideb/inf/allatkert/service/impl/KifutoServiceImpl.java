package hu.unideb.inf.allatkert.service.impl;

import hu.unideb.inf.allatkert.data.entity.FelhasznaloEntity;
import hu.unideb.inf.allatkert.data.entity.KifutoEntity;
import hu.unideb.inf.allatkert.data.repository.AllatRepository;
import hu.unideb.inf.allatkert.data.repository.FelhasznaloRepository;
import hu.unideb.inf.allatkert.data.repository.KifutoRepository;
import hu.unideb.inf.allatkert.service.Jogok;
import hu.unideb.inf.allatkert.service.KifutoService;
import hu.unideb.inf.allatkert.service.dto.KifutoDto;
import hu.unideb.inf.allatkert.service.dto.KifutoMentesDto;
import hu.unideb.inf.allatkert.service.exception.HibasKeresException;
import hu.unideb.inf.allatkert.service.exception.NemTalalhatoException;
import hu.unideb.inf.allatkert.service.mapper.KifutoMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class KifutoServiceImpl implements KifutoService {

    private final KifutoRepository kifutoRepo;
    private final AllatRepository allatRepo;
    private final FelhasznaloRepository felhRepo;
    private final KifutoMapper mapper;

    public KifutoServiceImpl(KifutoRepository kifutoRepo, AllatRepository allatRepo,
                             FelhasznaloRepository felhRepo, KifutoMapper mapper) {
        this.kifutoRepo = kifutoRepo;
        this.allatRepo = allatRepo;
        this.felhRepo = felhRepo;
        this.mapper = mapper;
    }

    @Override
    public List<KifutoDto> findAll() {
        return mapper.toDtos(kifutoRepo.findAllByOrderByZonaAscNevAsc());
    }

    @Override
    public KifutoDto findById(Long id) {
        return mapper.toDto(keres(id));
    }

    @Override
    @Transactional
    public KifutoDto letrehoz(KifutoMentesDto dto) {
        KifutoEntity e = new KifutoEntity();
        mapper.frissit(dto, e);
        e.setGondozok(gondozokBetoltese(dto.gondozoIdk()));
        return mapper.toDto(kifutoRepo.saveAndFlush(e));
    }

    @Override
    @Transactional
    public KifutoDto modosit(Long id, KifutoMentesDto dto) {
        KifutoEntity e = keres(id);
        long allatokSzama = allatRepo.countByKifuto_Id(id);
        if (dto.kapacitas() < allatokSzama) {
            throw new HibasKeresException("A kapacitás nem lehet kisebb, mint a kifutóban élő állatok száma ("
                    + allatokSzama + ").");
        }
        mapper.frissit(dto, e);
        e.setGondozok(gondozokBetoltese(dto.gondozoIdk()));
        return mapper.toDto(kifutoRepo.saveAndFlush(e));
    }

    @Override
    @Transactional
    public void torol(Long id) {
        KifutoEntity e = keres(id);
        if (allatRepo.countByKifuto_Id(id) > 0) {
            throw new HibasKeresException("A kifutó nem törölhető, amíg állatok élnek benne.");
        }
        kifutoRepo.delete(e);
    }

    /** Csak GONDOZO jogosultságú felhasználó osztható be egy kifutóhoz. */
    private Set<FelhasznaloEntity> gondozokBetoltese(List<Long> idk) {
        if (idk == null || idk.isEmpty()) {
            return new HashSet<>();
        }
        Set<FelhasznaloEntity> gondozok = new HashSet<>(felhRepo.findAllById(idk));
        if (gondozok.size() != new HashSet<>(idk).size()) {
            throw new HibasKeresException("Ismeretlen gondozó azonosító.");
        }
        for (FelhasznaloEntity f : gondozok) {
            if (!f.vanJoga(Jogok.GONDOZO)) {
                throw new HibasKeresException(f.getNev() + " nem gondozó, ezért nem osztható be kifutóhoz.");
            }
        }
        return gondozok;
    }

    private KifutoEntity keres(Long id) {
        return kifutoRepo.findById(id).orElseThrow(() -> new NemTalalhatoException("kifutó", id));
    }
}
