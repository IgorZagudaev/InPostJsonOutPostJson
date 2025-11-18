package ru.pet.InPostJsonOutPostJson.domain.models.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
public class CourtDto {
    private Long id;
    private String name;
    private String description;
    private Instant updatedAt;
    private Instant createdAt;

}
