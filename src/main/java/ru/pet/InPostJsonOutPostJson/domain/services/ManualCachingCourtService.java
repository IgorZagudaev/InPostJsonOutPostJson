package ru.pet.InPostJsonOutPostJson.domain.services;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import ru.pet.InPostJsonOutPostJson.globalExceptionHandler.CourtNotFoundException;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtCreateRequest;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtUpdateRequest;
import ru.pet.InPostJsonOutPostJson.domain.models.entity.CourtEntity;
import ru.pet.InPostJsonOutPostJson.domain.repositories.CourtRepository;

import java.util.concurrent.TimeUnit;

@Service
@AllArgsConstructor
@Slf4j
public class ManualCachingCourtService implements CourtService {

    private final String CACHE_KEY_PREFIX = "court";
    private final int CACHE_TTL_MINUTE = 1;

    private final CourtRepository courtRepository;
    private final RedisTemplate<String, CourtEntity> redisTemplate;

    public CourtEntity getCourtByID(Long id) {
        CourtEntity courtEntityFromCache = redisTemplate.opsForValue().get(CACHE_KEY_PREFIX + id);
        if (courtEntityFromCache != null) {
            log.info("Court {} found in Redis", id);
            return courtEntityFromCache;
        }

        CourtEntity courtEntityFromDB= courtRepository.findById(id)
                .orElseThrow( ()-> new CourtNotFoundException("Court not found"));

        redisTemplate.opsForValue().set(CACHE_KEY_PREFIX + id, courtEntityFromDB,CACHE_TTL_MINUTE, TimeUnit.MINUTES);
        log.info("Court {} found in database and set in Redis", id);

        return courtEntityFromDB;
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
        courtRepository.findById(id)
                .orElseThrow(()-> new CourtNotFoundException("Court not found for update"));
        courtRepository.deleteById(id);

        redisTemplate.delete(CACHE_KEY_PREFIX+id);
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

        CourtEntity updated = courtRepository.save(existing);

        redisTemplate.delete(CACHE_KEY_PREFIX+id);
        return updated;
    }
}
