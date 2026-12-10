package com.cituccs.sims.repository;

import com.cituccs.sims.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Long> {

    List<Location> findByProvinceIgnoreCase(String province);

    List<Location> findByPlaceNameContainingIgnoreCase(String placeName);

    // used for "nearby" searches, the service computes the box around a point
    List<Location> findByLatitudeBetweenAndLongitudeBetween(double minLat, double maxLat,
                                                            double minLng, double maxLng);
}
