package hu.unideb.inf.allatkert.service.mapper;

import hu.unideb.inf.allatkert.data.entity.AllatEntity;
import hu.unideb.inf.allatkert.data.entity.CimkeEntity;
import hu.unideb.inf.allatkert.service.dto.AllatDto;
import hu.unideb.inf.allatkert.service.dto.AllatMentesDto;
import hu.unideb.inf.allatkert.service.dto.CimkeDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AllatMapper {

    @Mapping(target = "fajId", source = "faj.id")
    @Mapping(target = "fajNev", source = "faj.nev")
    @Mapping(target = "kifutoId", source = "kifuto.id")
    @Mapping(target = "kifutoNev", source = "kifuto.nev")
    @Mapping(target = "zona", source = "kifuto.zona")
    AllatDto toDto(AllatEntity e);

    List<AllatDto> toDtos(List<AllatEntity> entities);

    CimkeDto toCimkeDto(CimkeEntity c);

    List<CimkeDto> toCimkeDtok(Set<CimkeEntity> cimkek);

    /** A kapcsolatokat (faj, kifutó, címkék) a service állítja be az azonosítók alapján. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "faj", ignore = true)
    @Mapping(target = "kifuto", ignore = true)
    @Mapping(target = "cimkek", ignore = true)
    void frissit(AllatMentesDto dto, @MappingTarget AllatEntity e);
}
