package hu.unideb.inf.allatkert.service;

import hu.unideb.inf.allatkert.data.entity.FelhasznaloEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Segédosztály: az aktuális kéréshez tartozó (a JwtFilter által beállított) felhasználó lekérdezése.
 * A tulajdonjog-alapú ellenőrzésekhez használjuk (pl. gondozó csak a saját kifutóit etetheti).
 */
@Component
public class BejelentkezettFelhasznalo {

    public FelhasznaloEntity get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof FelhasznaloEntity felhasznalo)) {
            throw new AccessDeniedException("Nincs bejelentkezett felhasználó");
        }
        return felhasznalo;
    }

    public Long id() {
        return get().getId();
    }

    public boolean admin() {
        return get().vanJoga(Jogok.ADMIN);
    }
}
