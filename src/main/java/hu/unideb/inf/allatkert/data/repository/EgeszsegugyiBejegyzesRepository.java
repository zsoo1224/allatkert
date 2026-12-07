package hu.unideb.inf.allatkert.data.repository;

import hu.unideb.inf.allatkert.data.entity.EgeszsegugyiBejegyzesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface EgeszsegugyiBejegyzesRepository extends JpaRepository<EgeszsegugyiBejegyzesEntity, Long> {

    List<EgeszsegugyiBejegyzesEntity> findAllByOrderByDatumDescIdDesc();

    List<EgeszsegugyiBejegyzesEntity> findAllByAllat_IdOrderByDatumDescIdDesc(Long allatId);

    /** Közelgő kontrollvizsgálatok egy időintervallumban */
    List<EgeszsegugyiBejegyzesEntity> findAllByKovetkezoVizsgalatBetweenOrderByKovetkezoVizsgalat(LocalDate tol, LocalDate ig);

    void deleteAllByAllat_Id(Long allatId);

    boolean existsByAllatorvos_Id(Long felhasznaloId);
}
