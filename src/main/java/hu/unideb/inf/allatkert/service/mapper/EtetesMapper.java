package hu.unideb.inf.allatkert.service.mapper;

import hu.unideb.inf.allatkert.data.entity.EtetesEntity;
import hu.unideb.inf.allatkert.service.dto.EtetesDto;
import hu.unideb.inf.allatkert.service.dto.EtetesMentesDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EtetesMapper {

    @Mapping(target = "allatId", source = "allat.id")
    @Mapping(target = "allatNev", source = "allat.nev")
    @Mapping(target = "fajNev", source = "allat.faj.nev")
    @Mapping(target = "gondozoId", source = "gondozo.id")
    @Mapping(target = "gondozoNev", source = "gondozo.nev")
    EtetesDto toDto(EtetesEntity e);

    List<EtetesDto> toDtos(List<EtetesEntity> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "allat", ignore = true)
    @Mapping(target = "gondozo", ignore = true)
    void frissit(EtetesMentesDto dto, @MappingTarget EtetesEntity e);
}
