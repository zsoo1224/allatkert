package hu.unideb.inf.allatkert.service.mapper;

import hu.unideb.inf.allatkert.data.entity.CimkeEntity;
import hu.unideb.inf.allatkert.service.dto.CimkeDto;
import hu.unideb.inf.allatkert.service.dto.CimkeMentesDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CimkeMapper {

    CimkeDto toDto(CimkeEntity e);

    List<CimkeDto> toDtos(List<CimkeEntity> entities);

    @Mapping(target = "id", ignore = true)
    void frissit(CimkeMentesDto dto, @MappingTarget CimkeEntity e);
}
