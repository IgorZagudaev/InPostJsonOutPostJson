package ru.pet.InPostJsonOutPostJson.domain.services.locking;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ru.pet.InPostJsonOutPostJson.domain.CacheMode;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtDto;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtUpdateRequest;
import ru.pet.InPostJsonOutPostJson.domain.models.entity.CourtEntity;
import ru.pet.InPostJsonOutPostJson.domain.models.mapper.CourtMapper;
import ru.pet.InPostJsonOutPostJson.domain.repositories.CourtRepository;
import ru.pet.InPostJsonOutPostJson.domain.services.CourtService;

import java.time.Duration;

@RestController
@Slf4j(topic = "RedisLockingController")
@AllArgsConstructor
@RequestMapping("/court/lock")
public class RedisLockingController {
    private final RedisLockingManager redisLockingManager;
    private final CourtMapper courtMapper;
    private final CourtService courtService;

    @PutMapping("/{id}")
    public ResponseEntity<CourtDto> updateUser(@PathVariable Long id,
                                               @RequestBody CourtUpdateRequest court,
                                               @RequestParam(defaultValue = "500") long workMs
                                               ) {
        log.info("Updating with locking court by id: {}", id);

        String lockKey = "court:" + id;
        var lockId = redisLockingManager.tryLock(lockKey, Duration.ofMinutes(1));
        if (lockId==null) {
            log.info("record is locking");
            throw  new ResponseStatusException(
                    HttpStatus.LOCKED,
                    "Lock has been acquired"
            );
        }

        try {

            try {
                Thread.sleep(workMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            CourtEntity courtEntity = courtService.updateCourt(id, court);
            CourtDto courtDto = courtMapper.toDto(courtEntity);
            log.info("Product has been updated");
            return  ResponseEntity.ok(courtDto);
        } finally {
            redisLockingManager.unlock(lockKey,lockId);
        }

    }
}
