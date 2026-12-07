package hu.unideb.inf.allatkert.service.mapper;

import hu.unideb.inf.allatkert.data.entity.FajEntity;
import hu.unideb.inf.allatkert.service.dto.FajDto;
import hu.unideb.inf.allatkert.service.dto.FajMentesDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface FajMapper {

    FajDto toDto(FajEntity e);

    List<FajDto> toDtos(List<FajEntity> entities);

    @Mapping(target = "id", ignore = true)
    void frissit(FajMentesDto dto, @MappingTarget FajEntity e);
}
