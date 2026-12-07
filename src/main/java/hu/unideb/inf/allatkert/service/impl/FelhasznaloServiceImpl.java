package hu.unideb.inf.allatkert.service.impl;

import hu.unideb.inf.allatkert.data.entity.FelhasznaloEntity;
import hu.unideb.inf.allatkert.data.entity.JogEntity;
import hu.unideb.inf.allatkert.data.entity.KifutoEntity;
import hu.unideb.inf.allatkert.data.repository.*;
import hu.unideb.inf.allatkert.service.BejelentkezettFelhasznalo;
import hu.unideb.inf.allatkert.service.FelhasznaloService;
import hu.unideb.inf.allatkert.service.Jogok;
import hu.unideb.inf.allatkert.service.dto.FelhasznaloDto;
import hu.unideb.inf.allatkert.service.dto.FelhasznaloMentesDto;
import hu.unideb.inf.allatkert.service.dto.RefDto;
import hu.unideb.inf.allatkert.service.exception.HibasKeresException;
import hu.unideb.inf.allatkert.service.exception.NemTalalhatoException;
import hu.unideb.inf.allatkert.service.mapper.FelhasznaloMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class FelhasznaloServiceImpl implements FelhasznaloService {

    private final FelhasznaloRepository felhRepo;
    private final JogRepository jogRepo;
    private final KifutoRepository kifutoRepo;
    private final EtetesRepository etetesRepo;
    private final EgeszsegugyiBejegyzesRepository bejegyzesRepo;
    private final FelhasznaloMapper mapper;
    private final PasswordEncoder passwordEncoder;
    private final BejelentkezettFelhasznalo bejelentkezett;

    public FelhasznaloServiceImpl(FelhasznaloRepository felhRepo, JogRepository jogRepo,
                                  KifutoRepository kifutoRepo, EtetesRepository etetesRepo,
                                  EgeszsegugyiBejegyzesRepository bejegyzesRepo, FelhasznaloMapper mapper,
                                  PasswordEncoder passwordEncoder, BejelentkezettFelhasznalo bejelentkezett) {
        this.felhRepo = felhRepo;
        this.jogRepo = jogRepo;
        this.kifutoRepo = kifutoRepo;
        this.etetesRepo = etetesRepo;
        this.bejegyzesRepo = bejegyzesRepo;
        this.mapper = mapper;
        this.passwordEncoder = passwordEncoder;
        this.bejelentkezett = bejelentkezett;
    }

    @Override
    public List<FelhasznaloDto> findAll() {
        return mapper.toDtos(felhRepo.findAll());
    }

    @Override
    public List<RefDto> gondozok() {
        return felhRepo.findAllByJogosultsagok_NevOrderByNev(Jogok.GONDOZO).stream()
                .map(f -> new RefDto(f.getId(), f.getNev()))
                .toList();
    }

    @Override
    @Transactional
    public FelhasznaloDto letrehoz(FelhasznaloMentesDto dto) {
        if (felhRepo.existsByFelhasznalonev(dto.felhasznalonev())) {
            throw new HibasKeresException("Ez a felhasználónév már foglalt.");
        }
        if (felhRepo.existsByEmail(dto.email())) {
            throw new HibasKeresException("Ez az e-mail cím már használatban van.");
        }
        if (dto.jelszo() == null || dto.jelszo().length() < 8) {
            throw new HibasKeresException("A jelszónak legalább 8 karakter hosszúnak kell lennie.");
        }

        FelhasznaloEntity e = new FelhasznaloEntity();
        mapper.frissit(dto, e);
        e.setJelszo(passwordEncoder.encode(dto.jelszo()));
        e.setJogosultsagok(jogokBetoltese(dto.jogosultsagok()));
        return mapper.toDto(felhRepo.saveAndFlush(e));
    }

    @Override
    @Transactional
    public FelhasznaloDto modosit(Long id, FelhasznaloMentesDto dto) {
        FelhasznaloEntity e = keres(id);

        if (id.equals(bejelentkezett.id()) && !dto.jogosultsagok().contains(Jogok.ADMIN)) {
            throw new HibasKeresException("A saját admin jogosultságodat nem veheted el.");
        }
        if (dto.jelszo() != null && !dto.jelszo().isBlank()) {
            if (dto.jelszo().length() < 8) {
                throw new HibasKeresException("A jelszónak legalább 8 karakter hosszúnak kell lennie.");
            }
            e.setJelszo(passwordEncoder.encode(dto.jelszo()));
        }

        boolean voltGondozo = e.vanJoga(Jogok.GONDOZO);
        mapper.frissit(dto, e);
        e.setJogosultsagok(jogokBetoltese(dto.jogosultsagok()));

        // Ha elvették a gondozói jogot, a kifutó-beosztásokból is kikerül
        if (voltGondozo && !e.vanJoga(Jogok.GONDOZO)) {
            beosztasokTorlese(id);
        }
        return mapper.toDto(felhRepo.saveAndFlush(e));
    }

    @Override
    @Transactional
    public void torol(Long id) {
        FelhasznaloEntity e = keres(id);
        if (id.equals(bejelentkezett.id())) {
            throw new HibasKeresException("Saját magadat nem törölheted.");
        }
        if (etetesRepo.existsByGondozo_Id(id) || bejegyzesRepo.existsByAllatorvos_Id(id)) {
            throw new HibasKeresException(e.getNev()
                    + " nem törölhető, mert vannak általa rögzített etetések vagy egészségügyi bejegyzések.");
        }
        beosztasokTorlese(id);
        felhRepo.delete(e);
    }

    private void beosztasokTorlese(Long felhId) {
        for (KifutoEntity k : kifutoRepo.findAllByGondozok_Id(felhId)) {
            k.getGondozok().removeIf(g -> g.getId().equals(felhId));
        }
    }

    private Set<JogEntity> jogokBetoltese(List<String> nevek) {
        Set<JogEntity> jogok = new HashSet<>();
        for (String nev : nevek) {
            jogok.add(jogRepo.findByNev(nev)
                    .orElseThrow(() -> new HibasKeresException("Ismeretlen jogosultság: " + nev)));
        }
        return jogok;
    }

    private FelhasznaloEntity keres(Long id) {
        return felhRepo.findById(id).orElseThrow(() -> new NemTalalhatoException("felhasználó", id));
    }
}
