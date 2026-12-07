package hu.unideb.inf.allatkert.service.impl;

import hu.unideb.inf.allatkert.data.entity.AllatEntity;
import hu.unideb.inf.allatkert.data.entity.EtetesEntity;
import hu.unideb.inf.allatkert.data.entity.FelhasznaloEntity;
import hu.unideb.inf.allatkert.data.repository.AllatRepository;
import hu.unideb.inf.allatkert.data.repository.EtetesRepository;
import hu.unideb.inf.allatkert.data.repository.FelhasznaloRepository;
import hu.unideb.inf.allatkert.data.repository.KifutoRepository;
import hu.unideb.inf.allatkert.service.BejelentkezettFelhasznalo;
import hu.unideb.inf.allatkert.service.EtetesService;
import hu.unideb.inf.allatkert.service.dto.EtetesDto;
import hu.unideb.inf.allatkert.service.dto.EtetesMentesDto;
import hu.unideb.inf.allatkert.service.exception.NemTalalhatoException;
import hu.unideb.inf.allatkert.service.mapper.EtetesMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Etetési napló.
 * Szabályok (a szerepkör-ellenőrzés a controllerben, a tulajdonjog-ellenőrzés itt történik):
 *  - gondozó csak a saját kifutóiban élő állatok etetését rögzítheti,
 *  - gondozó csak a saját maga által rögzített etetést módosíthatja / törölheti,
 *  - admin mindent megtehet.
 */
@Service
@Transactional(readOnly = true)
public class EtetesServiceImpl implements EtetesService {

    private final EtetesRepository etetesRepo;
    private final AllatRepository allatRepo;
    private final KifutoRepository kifutoRepo;
    private final FelhasznaloRepository felhRepo;
    private final EtetesMapper mapper;
    private final BejelentkezettFelhasznalo bejelentkezett;

    public EtetesServiceImpl(EtetesRepository etetesRepo, AllatRepository allatRepo, KifutoRepository kifutoRepo,
                             FelhasznaloRepository felhRepo, EtetesMapper mapper,
                             BejelentkezettFelhasznalo bejelentkezett) {
        this.etetesRepo = etetesRepo;
        this.allatRepo = allatRepo;
        this.kifutoRepo = kifutoRepo;
        this.felhRepo = felhRepo;
        this.mapper = mapper;
        this.bejelentkezett = bejelentkezett;
    }

    @Override
    public List<EtetesDto> findAll(Long allatId) {
        if (allatId != null) {
            return mapper.toDtos(etetesRepo.findAllByAllat_IdOrderByIdopontDesc(allatId));
        }
        return mapper.toDtos(etetesRepo.findAllByOrderByIdopontDesc());
    }

    @Override
    @Transactional
    public EtetesDto letrehoz(EtetesMentesDto dto) {
        FelhasznaloEntity felh = bejelentkezett.get();
        AllatEntity allat = allatKeres(dto.allatId());
        sajatAllatEllenorzes(felh, allat);

        EtetesEntity e = new EtetesEntity();
        mapper.frissit(dto, e);
        e.setAllat(allat);
        e.setGondozo(felhRepo.getReferenceById(felh.getId()));
        if (e.getIdopont() == null) {
            e.setIdopont(LocalDateTime.now());
        }
        return mapper.toDto(etetesRepo.save(e));
    }

    @Override
    @Transactional
    public EtetesDto modosit(Long id, EtetesMentesDto dto) {
        FelhasznaloEntity felh = bejelentkezett.get();
        EtetesEntity e = keres(id);
        tulajdonosEllenorzes(felh, e);

        AllatEntity allat = allatKeres(dto.allatId());
        sajatAllatEllenorzes(felh, allat);

        LocalDateTime regiIdopont = e.getIdopont();
        mapper.frissit(dto, e);
        e.setAllat(allat);
        if (e.getIdopont() == null) {
            e.setIdopont(regiIdopont);
        }
        return mapper.toDto(etetesRepo.save(e));
    }

    @Override
    @Transactional
    public void torol(Long id) {
        EtetesEntity e = keres(id);
        tulajdonosEllenorzes(bejelentkezett.get(), e);
        etetesRepo.delete(e);
    }

    private void sajatAllatEllenorzes(FelhasznaloEntity felh, AllatEntity allat) {
        if (bejelentkezett.admin()) {
            return;
        }
        if (!kifutoRepo.existsByIdAndGondozok_Id(allat.getKifuto().getId(), felh.getId())) {
            throw new AccessDeniedException("Csak a saját kifutóidban élő állatok etetését rögzítheted. ("
                    + allat.getNev() + " a(z) " + allat.getKifuto().getNev() + " kifutóban él.)");
        }
    }

    private void tulajdonosEllenorzes(FelhasznaloEntity felh, EtetesEntity e) {
        if (!bejelentkezett.admin() && !e.getGondozo().getId().equals(felh.getId())) {
            throw new AccessDeniedException("Csak a saját magad által rögzített etetést módosíthatod vagy törölheted.");
        }
    }

    private AllatEntity allatKeres(Long id) {
        return allatRepo.findById(id).orElseThrow(() -> new NemTalalhatoException("állat", id));
    }

    private EtetesEntity keres(Long id) {
        return etetesRepo.findById(id).orElseThrow(() -> new NemTalalhatoException("etetés", id));
    }
}
