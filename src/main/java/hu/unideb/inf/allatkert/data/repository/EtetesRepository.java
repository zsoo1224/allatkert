package hu.unideb.inf.allatkert.data.repository;

import hu.unideb.inf.allatkert.data.entity.EtetesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface EtetesRepository extends JpaRepository<EtetesEntity, Long> {

    List<EtetesEntity> findAllByOrderByIdopontDesc();

    List<EtetesEntity> findAllByAllat_IdOrderByIdopontDesc(Long allatId);

    List<EtetesEntity> findTop6ByOrderByIdopontDesc();

    long countByIdopontBetween(LocalDateTime tol, LocalDateTime ig);

    void deleteAllByAllat_Id(Long allatId);

    boolean existsByGondozo_Id(Long felhasznaloId);
}
