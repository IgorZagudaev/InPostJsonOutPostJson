package ru.pet.InPostJsonOutPostJson.domain.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ru.pet.InPostJsonOutPostJson.globalExceptionHandler.CourtNotFoundException;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtCreateRequest;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtUpdateRequest;
import ru.pet.InPostJsonOutPostJson.domain.models.entity.CourtEntity;
import ru.pet.InPostJsonOutPostJson.domain.repositories.CourtRepository;

@Service
@AllArgsConstructor
@Slf4j
@Transactional(readOnly = true)
@Primary
public class CourtServiceNoCache implements CourtService {
    private final CourtRepository courtRepository;

    public CourtEntity getCourtByID(Long id) {
        return courtRepository.findById(id)
                .orElseThrow( ()-> new CourtNotFoundException("Court not found"));
    }

    @Transactional(isolation = Isolation.DEFAULT)
    public CourtEntity createCourt(CourtCreateRequest court) {
        CourtEntity courtEntity = CourtEntity.builder()
                .name(court.name())
                .description(court.description())
                .build();
        return courtRepository.save(courtEntity);
    }

    @Transactional
    public void deleteCourt(Long id) {
        courtRepository.deleteById(id);
    }

    @Transactional
    public CourtEntity updateCourt(Long id, CourtUpdateRequest court) {
        CourtEntity existing = courtRepository.findById(id)
                .orElseThrow(()-> new CourtNotFoundException("Court not found for update"));

        if (court.name() != null) {
            existing.setName(court.name());
        }
        if (court.description() != null) {
            existing.setDescription(court.description());
        }
        return courtRepository.save(existing);
    }

}
