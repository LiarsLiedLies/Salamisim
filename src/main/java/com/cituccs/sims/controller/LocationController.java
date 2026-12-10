package com.cituccs.sims.controller;

import com.cituccs.sims.dto.LocationDto;
import com.cituccs.sims.dto.LocationRequest;
import com.cituccs.sims.service.AuthService;
import com.cituccs.sims.service.LocationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;
    private final AuthService authService;

    public LocationController(LocationService locationService, AuthService authService) {
        this.locationService = locationService;
        this.authService = authService;
    }

    @GetMapping
    public List<LocationDto> getAll(@RequestParam(required = false) String search) {
        if (search != null && !search.isBlank()) {
            return locationService.search(search);
        }
        return locationService.getAllLocations();
    }

    @GetMapping("/{id}")
    public LocationDto getOne(@PathVariable Long id) {
        return locationService.getLocation(id);
    }

    @GetMapping("/nearby")
    public List<LocationDto> getNearby(@RequestParam double lat, @RequestParam double lng,
                                       @RequestParam(defaultValue = "5") double radiusKm) {
        return locationService.getNearby(lat, lng, radiusKm);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LocationDto create(@RequestBody LocationRequest request, HttpSession session) {
        authService.getCurrentUserId(session); // must be logged in to add a place
        return locationService.createLocation(request);
    }
}
