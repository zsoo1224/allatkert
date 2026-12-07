package hu.unideb.inf.allatkert.service.impl;

import hu.unideb.inf.allatkert.data.repository.*;
import hu.unideb.inf.allatkert.service.StatisztikaService;
import hu.unideb.inf.allatkert.service.dto.StatisztikaDto;
import hu.unideb.inf.allatkert.service.mapper.BejegyzesMapper;
import hu.unideb.inf.allatkert.service.mapper.EtetesMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class StatisztikaServiceImpl implements StatisztikaService {

    private final AllatRepository allatRepo;
    private final FajRepository fajRepo;
    private final KifutoRepository kifutoRepo;
    private final EtetesRepository etetesRepo;
    private final EgeszsegugyiBejegyzesRepository bejegyzesRepo;
    private final EtetesMapper etetesMapper;
    private final BejegyzesMapper bejegyzesMapper;

    public StatisztikaServiceImpl(AllatRepository allatRepo, FajRepository fajRepo, KifutoRepository kifutoRepo,
                                  EtetesRepository etetesRepo, EgeszsegugyiBejegyzesRepository bejegyzesRepo,
                                  EtetesMapper etetesMapper, BejegyzesMapper bejegyzesMapper) {
        this.allatRepo = allatRepo;
        this.fajRepo = fajRepo;
        this.kifutoRepo = kifutoRepo;
        this.etetesRepo = etetesRepo;
        this.bejegyzesRepo = bejegyzesRepo;
        this.etetesMapper = etetesMapper;
        this.bejegyzesMapper = bejegyzesMapper;
    }

    @Override
    public StatisztikaDto attekintes() {
        LocalDate ma = LocalDate.now();

        List<StatisztikaDto.ZonaStatDto> zonak = allatRepo.allatokZonankent().stream()
                .map(sor -> new StatisztikaDto.ZonaStatDto((String) sor[0], ((Number) sor[1]).longValue()))
                .toList();

        return new StatisztikaDto(
                allatRepo.count(),
                fajRepo.count(),
                kifutoRepo.count(),
                etetesRepo.countByIdopontBetween(ma.atStartOfDay(), ma.plusDays(1).atStartOfDay()),
                zonak,
                bejegyzesMapper.toDtos(
                        bejegyzesRepo.findAllByKovetkezoVizsgalatBetweenOrderByKovetkezoVizsgalat(ma, ma.plusDays(14))),
                etetesMapper.toDtos(etetesRepo.findTop6ByOrderByIdopontDesc())
        );
    }
}
