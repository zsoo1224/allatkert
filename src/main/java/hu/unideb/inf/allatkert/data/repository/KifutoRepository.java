package hu.unideb.inf.allatkert.data.repository;

import hu.unideb.inf.allatkert.data.entity.KifutoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KifutoRepository extends JpaRepository<KifutoEntity, Long> {

    List<KifutoEntity> findAllByOrderByZonaAscNevAsc();

    /** Igaz, ha a felhasználó be van osztva gondozóként az adott kifutóhoz. */
    boolean existsByIdAndGondozok_Id(Long kifutoId, Long felhasznaloId);

    List<KifutoEntity> findAllByGondozok_Id(Long felhasznaloId);
}
