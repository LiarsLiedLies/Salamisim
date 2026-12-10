package com.cituccs.sims.service;

import com.cituccs.sims.dto.LocationDto;
import com.cituccs.sims.dto.LocationRequest;
import com.cituccs.sims.entity.Location;
import com.cituccs.sims.repository.LocationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class LocationService {

    // rough bounding box of the Philippines, the app only allows pins inside it
    private static final double PH_MIN_LAT = 4.5;
    private static final double PH_MAX_LAT = 21.5;
    private static final double PH_MIN_LNG = 116.0;
    private static final double PH_MAX_LNG = 127.0;

    private final LocationRepository locationRepository;

    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    public List<LocationDto> getAllLocations() {
        return locationRepository.findAll().stream().map(LocationDto::from).toList();
    }

    public LocationDto getLocation(Long id) {
        return LocationDto.from(findLocation(id));
    }

    public List<LocationDto> search(String name) {
        return locationRepository.findByPlaceNameContainingIgnoreCase(name).stream()
                .map(LocationDto::from).toList();
    }

    public List<LocationDto> getNearby(double lat, double lng, double radiusKm) {
        double[] box = boundingBox(lat, lng, radiusKm);
        return locationRepository.findByLatitudeBetweenAndLongitudeBetween(box[0], box[1], box[2], box[3])
                .stream().map(LocationDto::from).toList();
    }

    public LocationDto createLocation(LocationRequest request) {
        return LocationDto.from(saveLocation(request));
    }

    public Location saveLocation(LocationRequest request) {
        if (request.placeName() == null || request.placeName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Place name is required");
        }
        if (!isInsidePhilippines(request.latitude(), request.longitude())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location must be inside the Philippines");
        }
        Location location = new Location();
        location.setPlaceName(request.placeName().trim());
        location.setProvince(request.province());
        location.setLatitude(request.latitude());
        location.setLongitude(request.longitude());
        return locationRepository.save(location);
    }

    public Location findLocation(Long id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Location not found"));
    }

    public static boolean isInsidePhilippines(double lat, double lng) {
        return lat >= PH_MIN_LAT && lat <= PH_MAX_LAT && lng >= PH_MIN_LNG && lng <= PH_MAX_LNG;
    }

    // returns {minLat, maxLat, minLng, maxLng} around a point
    // 1 degree of latitude is about 111 km, longitude degrees get smaller away from the equator
    public static double[] boundingBox(double lat, double lng, double radiusKm) {
        double latDiff = radiusKm / 111.0;
        double lngDiff = radiusKm / (111.0 * Math.cos(Math.toRadians(lat)));
        return new double[]{lat - latDiff, lat + latDiff, lng - lngDiff, lng + lngDiff};
    }
}
