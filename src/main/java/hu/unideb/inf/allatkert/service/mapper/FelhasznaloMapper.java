package hu.unideb.inf.allatkert.service.mapper;

import hu.unideb.inf.allatkert.data.entity.FelhasznaloEntity;
import hu.unideb.inf.allatkert.data.entity.JogEntity;
import hu.unideb.inf.allatkert.service.dto.FelhasznaloDto;
import hu.unideb.inf.allatkert.service.dto.FelhasznaloMentesDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FelhasznaloMapper {

    FelhasznaloDto toDto(FelhasznaloEntity e);

    List<FelhasznaloDto> toDtos(List<FelhasznaloEntity> entities);

    /** A jelszót és a jogosultságokat a service kezeli. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "jelszo", ignore = true)
    @Mapping(target = "jogosultsagok", ignore = true)
    void frissit(FelhasznaloMentesDto dto, @MappingTarget FelhasznaloEntity e);

    /** Jogosultság-entitások -> jogosultságnevek listája */
    default List<String> jogNevek(Set<JogEntity> jogok) {
        if (jogok == null) {
            return List.of();
        }
        return jogok.stream().map(JogEntity::getNev).sorted().toList();
    }
}
