package com.cituccs.sims.repository;

import com.cituccs.sims.entity.Photo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PhotoRepository extends JpaRepository<Photo, Long> {

    List<Photo> findByMemoryId(Long memoryId);
}
