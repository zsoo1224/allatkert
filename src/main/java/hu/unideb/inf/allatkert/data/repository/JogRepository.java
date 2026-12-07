package hu.unideb.inf.allatkert.data.repository;

import hu.unideb.inf.allatkert.data.entity.JogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JogRepository extends JpaRepository<JogEntity, Long> {

    Optional<JogEntity> findByNev(String nev);
}
