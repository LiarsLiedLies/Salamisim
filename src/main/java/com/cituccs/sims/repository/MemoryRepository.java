package com.cituccs.sims.repository;

import com.cituccs.sims.entity.Memory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MemoryRepository extends JpaRepository<Memory, Long> {

    List<Memory> findByAuthorIdOrderByCreatedAtDesc(Long authorId);

    List<Memory> findTop10ByOrderByCreatedAtDesc();

    List<Memory> findByLocationIdOrderByCreatedAtDesc(Long locationId);

    List<Memory> findByLocationLatitudeBetweenAndLocationLongitudeBetween(double minLat, double maxLat,
                                                                          double minLng, double maxLng);
}
