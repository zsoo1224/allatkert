package hu.unideb.inf.allatkert.data.repository;

import hu.unideb.inf.allatkert.data.entity.AllatEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AllatRepository extends JpaRepository<AllatEntity, Long> {

    List<AllatEntity> findAllByOrderByNev();

    /** Azok az állatok, amelyek a megadott gondozó kifutóiban élnek. */
    List<AllatEntity> findAllByKifuto_Gondozok_IdOrderByNev(Long gondozoId);

    List<AllatEntity> findAllByCimkek_Id(Long cimkeId);

    long countByKifuto_Id(Long kifutoId);

    boolean existsByFaj_Id(Long fajId);

    /** Állatok száma zónánként: [zona, darab] */
    @Query("SELECT k.zona, COUNT(a) FROM AllatEntity a JOIN a.kifuto k GROUP BY k.zona ORDER BY k.zona")
    List<Object[]> allatokZonankent();
}
