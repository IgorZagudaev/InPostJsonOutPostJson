package ru.pet.InPostJsonOutPostJson.controllers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.pet.InPostJsonOutPostJson.domain.CacheMode;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtCreateRequest;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtDto;
import ru.pet.InPostJsonOutPostJson.domain.models.dto.CourtUpdateRequest;
import ru.pet.InPostJsonOutPostJson.domain.models.entity.CourtEntity;
import ru.pet.InPostJsonOutPostJson.domain.models.mapper.CourtMapper;
import ru.pet.InPostJsonOutPostJson.domain.services.CourtService;
import ru.pet.InPostJsonOutPostJson.domain.services.CourtServiceNoCache;
import ru.pet.InPostJsonOutPostJson.domain.services.CourtServiceSpringAnnotationCache;
import ru.pet.InPostJsonOutPostJson.domain.services.ManualCachingCourtService;



@RestController
@RequestMapping("/court")
@AllArgsConstructor
@Slf4j
public class CourtController {

    private final CourtServiceNoCache courtServiceNoCache;
    private final CourtMapper courtMapper;
    private final ManualCachingCourtService manualCachingCourtService;
    private final CourtServiceSpringAnnotationCache courtServiceSpringAnnotationCache;

    @PostMapping
    public ResponseEntity<CourtDto> createCourt(@RequestBody CourtCreateRequest court,
                                                @RequestParam(value ="cacheMode",defaultValue = "NO_CACHE") CacheMode cacheMode) {
        log.info("Creating court: {}", court);
        CourtService courtService = resolveCourtService(cacheMode);
        CourtEntity courtEntity = courtService.createCourt(court);
        CourtDto courtDto = courtMapper.toDto(courtEntity);
        return ResponseEntity.status(HttpStatus.CREATED).body(courtDto);
    }

    private CourtService resolveCourtService(CacheMode cacheMode) {
        return switch (cacheMode) {
            case NO_CACHE -> courtServiceNoCache;
            case MANUAL_CACHING -> manualCachingCourtService;
            case SPRING_CACHING -> courtServiceSpringAnnotationCache;
            default -> courtServiceNoCache;
        };
    }


    @GetMapping("/{id}")
    public ResponseEntity<CourtDto> getUserById(@PathVariable Long id,
                                                @RequestParam(value ="cacheMode",defaultValue = "NO_CACHE") CacheMode cacheMode) {
        log.info("Getting court by id: {}", id);
        try {
            CourtService courtService = resolveCourtService(cacheMode);
            CourtEntity courtEntity = courtService.getCourtByID(id);
            CourtDto courtDto = courtMapper.toDto(courtEntity);
            return ResponseEntity.ok(courtDto);
        } catch (Exception e) {
            log.error("Error getting court by id: {}", id, e);
            return (ResponseEntity<CourtDto>) ResponseEntity.status(HttpStatus.NOT_FOUND);
        }

    }

    @PutMapping("/{id}")
    public ResponseEntity<CourtDto> updateUser(@PathVariable Long id, @RequestBody CourtUpdateRequest court,
                                               @RequestParam(value ="cacheMode",defaultValue = "NO_CACHE") CacheMode cacheMode) {
        log.info("Updating court by id: {}", id);
        CourtService courtService = resolveCourtService(cacheMode);
        CourtEntity courtEntity = courtService.updateCourt(id, court);
        CourtDto courtDto = courtMapper.toDto(courtEntity);
        return  ResponseEntity.ok(courtDto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id,
                                           @RequestParam(value ="cacheMode",defaultValue = "NO_CACHE") CacheMode cacheMode) {
        log.info("Deleting court by id: {}", id);
        CourtService courtService = resolveCourtService(cacheMode);
        courtService.deleteCourt(id);
        return ResponseEntity.noContent().build();
    }

}
