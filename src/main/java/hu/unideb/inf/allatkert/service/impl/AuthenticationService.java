package hu.unideb.inf.allatkert.service.impl;

import hu.unideb.inf.allatkert.data.entity.FelhasznaloEntity;
import hu.unideb.inf.allatkert.service.BejelentkezettFelhasznalo;
import hu.unideb.inf.allatkert.service.dto.BejelentkezesDto;
import hu.unideb.inf.allatkert.service.dto.BejelentkezesValaszDto;
import hu.unideb.inf.allatkert.service.dto.FelhasznaloDto;
import hu.unideb.inf.allatkert.service.mapper.FelhasznaloMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Bejelentkezés. Nyilvános regisztráció nincs: felhasználót csak admin hozhat létre,
 * így senki nem adhat magának jogosultságot.
 */
@Service
public class AuthenticationService {

    private final AuthenticationManager authManager;
    private final TokenService tokenService;
    private final FelhasznaloMapper mapper;
    private final BejelentkezettFelhasznalo bejelentkezett;

    public AuthenticationService(AuthenticationManager authManager, TokenService tokenService,
                                 FelhasznaloMapper mapper, BejelentkezettFelhasznalo bejelentkezett) {
        this.authManager = authManager;
        this.tokenService = tokenService;
        this.mapper = mapper;
        this.bejelentkezett = bejelentkezett;
    }

    /** Hibás adatok esetén az AuthenticationManager BadCredentialsException-t dob (-> 401). */
    public BejelentkezesValaszDto bejelentkezes(BejelentkezesDto dto) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.felhasznalonev(), dto.jelszo()));

        FelhasznaloEntity felhasznalo = (FelhasznaloEntity) auth.getPrincipal();
        return new BejelentkezesValaszDto(tokenService.generateToken(felhasznalo), mapper.toDto(felhasznalo));
    }

    public FelhasznaloDto en() {
        return mapper.toDto(bejelentkezett.get());
    }
}
