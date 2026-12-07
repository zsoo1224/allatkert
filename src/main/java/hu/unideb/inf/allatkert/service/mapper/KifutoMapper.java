package hu.unideb.inf.allatkert.service.mapper;

import hu.unideb.inf.allatkert.data.entity.FelhasznaloEntity;
import hu.unideb.inf.allatkert.data.entity.KifutoEntity;
import hu.unideb.inf.allatkert.service.dto.KifutoDto;
import hu.unideb.inf.allatkert.service.dto.KifutoMentesDto;
import hu.unideb.inf.allatkert.service.dto.RefDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface KifutoMapper {

    KifutoDto toDto(KifutoEntity e);

    List<KifutoDto> toDtos(List<KifutoEntity> entities);

    /** Gondozó -> {id, nev} */
    RefDto toRef(FelhasznaloEntity f);

    List<RefDto> toRefek(Set<FelhasznaloEntity> gondozok);

    /** A gondozókat a service állítja be az azonosítók alapján. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gondozok", ignore = true)
    void frissit(KifutoMentesDto dto, @MappingTarget KifutoEntity e);
}
