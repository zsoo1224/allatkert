package hu.unideb.inf.allatkert.data.repository;

import hu.unideb.inf.allatkert.data.entity.FajEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FajRepository extends JpaRepository<FajEntity, Long> {

    List<FajEntity> findAllByOrderByNev();
}
