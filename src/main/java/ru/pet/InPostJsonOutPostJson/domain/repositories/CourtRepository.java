package ru.pet.InPostJsonOutPostJson.domain.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.pet.InPostJsonOutPostJson.domain.models.entity.CourtEntity;

@Repository
public interface CourtRepository extends JpaRepository<CourtEntity, Long> {
}
