package hu.unideb.inf.allatkert.service.mapper;

import hu.unideb.inf.allatkert.data.entity.EgeszsegugyiBejegyzesEntity;
import hu.unideb.inf.allatkert.service.dto.BejegyzesDto;
import hu.unideb.inf.allatkert.service.dto.BejegyzesMentesDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BejegyzesMapper {

    @Mapping(target = "allatId", source = "allat.id")
    @Mapping(target = "allatNev", source = "allat.nev")
    @Mapping(target = "allatorvosId", source = "allatorvos.id")
    @Mapping(target = "allatorvosNev", source = "allatorvos.nev")
    BejegyzesDto toDto(EgeszsegugyiBejegyzesEntity e);

    List<BejegyzesDto> toDtos(List<EgeszsegugyiBejegyzesEntity> entities);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "allat", ignore = true)
    @Mapping(target = "allatorvos", ignore = true)
    void frissit(BejegyzesMentesDto dto, @MappingTarget EgeszsegugyiBejegyzesEntity e);
}
