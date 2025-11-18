package ru.pet.InPostJsonOutPostJson.domain.models.mapper;

import org.mapstruct.Mapper;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtDto;
import ru.pet.InPostJsonOutPostJson.domain.models.entity.CourtEntity;

@Mapper(componentModel = "spring")
public interface CourtMapper {
    CourtDto toDto(CourtEntity court);
    CourtEntity toEntity(CourtDto court);

}
