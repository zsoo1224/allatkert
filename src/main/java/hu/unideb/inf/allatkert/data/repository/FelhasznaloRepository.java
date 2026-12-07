package hu.unideb.inf.allatkert.data.repository;

import hu.unideb.inf.allatkert.data.entity.FelhasznaloEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FelhasznaloRepository extends JpaRepository<FelhasznaloEntity, Long> {

    Optional<FelhasznaloEntity> findByFelhasznalonev(String felhasznalonev);

    boolean existsByFelhasznalonev(String felhasznalonev);

    boolean existsByEmail(String email);

    /** Adott jogosultsággal rendelkező felhasználók, pl. az összes gondozó */
    List<FelhasznaloEntity> findAllByJogosultsagok_NevOrderByNev(String jogNev);
}
