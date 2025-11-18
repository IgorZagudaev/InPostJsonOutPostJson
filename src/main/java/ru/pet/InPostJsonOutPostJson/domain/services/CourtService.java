package ru.pet.InPostJsonOutPostJson.domain.services;

import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtCreateRequest;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtUpdateRequest;
import ru.pet.InPostJsonOutPostJson.domain.models.entity.CourtEntity;

public interface CourtService {
    CourtEntity createCourt(CourtCreateRequest court);
    CourtEntity updateCourt(Long id, CourtUpdateRequest court);
    void deleteCourt(Long id);
    CourtEntity getCourtByID(Long id);
}
