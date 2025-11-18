package ru.pet.InPostJsonOutPostJson.domain.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtCreateRequest;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtUpdateRequest;
import ru.pet.InPostJsonOutPostJson.domain.models.entity.CourtEntity;
import ru.pet.InPostJsonOutPostJson.domain.repositories.CourtRepository;
import ru.pet.InPostJsonOutPostJson.globalExceptionHandler.CourtNotFoundException;


/*
Здесь:
@CacheEvict выполняется вне транзакции БД
По умолчанию Spring не интегрирует кэш-операции в транзакции БД. Это означает:

Если метод помечен @Transactional, а внутри него есть @CacheEvict,
То кэш будет очищен сразу при вызове метода (до коммита транзакции БД!),
И если транзакция БД потом откатится — кэш уже не восстановится, что приведёт к несогласованности данных.

Чтобы работало согласовано требуются дополнительные настройки/манипуляции:
CacheManager с .transactionAware()
*/

@Service
@AllArgsConstructor
@Slf4j
public class CourtServiceSpringAnnotationCache implements CourtService {
    private final CourtRepository courtRepository;

    @Cacheable(value = "court", key = "#id")
    public CourtEntity getCourtByID(Long id) {
        log.info("Getting court with @Cacheable by id: {}", id);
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
    @CacheEvict(value = "court", key = "#id")
    public void deleteCourt(Long id) {
        courtRepository.deleteById(id);
    }

    @Transactional
    @CacheEvict(value = "court", key = "#id")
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
