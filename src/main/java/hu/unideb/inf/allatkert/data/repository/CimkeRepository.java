package hu.unideb.inf.allatkert.data.repository;

import hu.unideb.inf.allatkert.data.entity.CimkeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CimkeRepository extends JpaRepository<CimkeEntity, Long> {

    List<CimkeEntity> findAllByOrderByNev();
}
