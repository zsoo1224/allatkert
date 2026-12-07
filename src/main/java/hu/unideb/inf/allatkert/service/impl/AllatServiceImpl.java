package hu.unideb.inf.allatkert.service.impl;

import hu.unideb.inf.allatkert.data.entity.AllatEntity;
import hu.unideb.inf.allatkert.data.entity.KifutoEntity;
import hu.unideb.inf.allatkert.data.repository.*;
import hu.unideb.inf.allatkert.service.AllatService;
import hu.unideb.inf.allatkert.service.BejelentkezettFelhasznalo;
import hu.unideb.inf.allatkert.service.dto.AllatDto;
import hu.unideb.inf.allatkert.service.dto.AllatMentesDto;
import hu.unideb.inf.allatkert.service.exception.HibasKeresException;
import hu.unideb.inf.allatkert.service.exception.NemTalalhatoException;
import hu.unideb.inf.allatkert.service.mapper.AllatMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class AllatServiceImpl implements AllatService {

    private final AllatRepository allatRepo;
    private final FajRepository fajRepo;
    private final KifutoRepository kifutoRepo;
    private final CimkeRepository cimkeRepo;
    private final EtetesRepository etetesRepo;
    private final EgeszsegugyiBejegyzesRepository bejegyzesRepo;
    private final AllatMapper mapper;
    private final BejelentkezettFelhasznalo bejelentkezett;

    public AllatServiceImpl(AllatRepository allatRepo, FajRepository fajRepo, KifutoRepository kifutoRepo,
                            CimkeRepository cimkeRepo, EtetesRepository etetesRepo,
                            EgeszsegugyiBejegyzesRepository bejegyzesRepo, AllatMapper mapper,
                            BejelentkezettFelhasznalo bejelentkezett) {
        this.allatRepo = allatRepo;
        this.fajRepo = fajRepo;
        this.kifutoRepo = kifutoRepo;
        this.cimkeRepo = cimkeRepo;
        this.etetesRepo = etetesRepo;
        this.bejegyzesRepo = bejegyzesRepo;
        this.mapper = mapper;
        this.bejelentkezett = bejelentkezett;
    }

    @Override
    public List<AllatDto> findAll() {
        return mapper.toDtos(allatRepo.findAllByOrderByNev());
    }

    @Override
    public List<AllatDto> sajatAllatok() {
        return mapper.toDtos(allatRepo.findAllByKifuto_Gondozok_IdOrderByNev(bejelentkezett.id()));
    }

    @Override
    public AllatDto findById(Long id) {
        return mapper.toDto(keres(id));
    }

    @Override
    @Transactional
    public AllatDto letrehoz(AllatMentesDto dto) {
        AllatEntity e = new AllatEntity();
        mapper.frissit(dto, e);
        kapcsolatokBeallitasa(e, dto, true);
        return mapper.toDto(allatRepo.save(e));
    }

    @Override
    @Transactional
    public AllatDto modosit(Long id, AllatMentesDto dto) {
        AllatEntity e = keres(id);
        boolean ujKifuto = !Objects.equals(e.getKifuto().getId(), dto.kifutoId());
        mapper.frissit(dto, e);
        kapcsolatokBeallitasa(e, dto, ujKifuto);
        return mapper.toDto(allatRepo.save(e));
    }

    @Override
    @Transactional
    public void torol(Long id) {
        AllatEntity e = keres(id);
        // Az állathoz tartozó naplóbejegyzések törlése (különben idegen kulcs hiba lenne)
        etetesRepo.deleteAllByAllat_Id(id);
        bejegyzesRepo.deleteAllByAllat_Id(id);
        allatRepo.delete(e);
    }

    private void kapcsolatokBeallitasa(AllatEntity e, AllatMentesDto dto, boolean kapacitasEllenorzes) {
        e.setFaj(fajRepo.findById(dto.fajId())
                .orElseThrow(() -> new NemTalalhatoException("faj", dto.fajId())));

        KifutoEntity kifuto = kifutoRepo.findById(dto.kifutoId())
                .orElseThrow(() -> new NemTalalhatoException("kifutó", dto.kifutoId()));
        if (kapacitasEllenorzes && allatRepo.countByKifuto_Id(kifuto.getId()) >= kifuto.getKapacitas()) {
            throw new HibasKeresException("A(z) " + kifuto.getNev() + " kifutó megtelt (kapacitás: "
                    + kifuto.getKapacitas() + ").");
        }
        e.setKifuto(kifuto);

        List<Long> cimkeIdk = dto.cimkeIdk() == null ? List.of() : dto.cimkeIdk();
        e.setCimkek(new HashSet<>(cimkeRepo.findAllById(cimkeIdk)));
    }

    private AllatEntity keres(Long id) {
        return allatRepo.findById(id).orElseThrow(() -> new NemTalalhatoException("állat", id));
    }
}
