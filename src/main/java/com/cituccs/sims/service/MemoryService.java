package com.cituccs.sims.service;

import com.cituccs.sims.dto.MemoryDto;
import com.cituccs.sims.dto.LocationRequest;
import com.cituccs.sims.dto.MemoryRequest;
import com.cituccs.sims.dto.PinRequest;
import com.cituccs.sims.entity.AppUser;
import com.cituccs.sims.entity.Location;
import com.cituccs.sims.entity.Memory;
import com.cituccs.sims.repository.MemoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MemoryService {

    private final MemoryRepository memoryRepository;
    private final AppUserService userService;
    private final LocationService locationService;
    private final FileStorageService fileStorageService;
    private final PromoFilterService promoFilter;

    public MemoryService(MemoryRepository memoryRepository, AppUserService userService,
                         LocationService locationService, FileStorageService fileStorageService,
                         PromoFilterService promoFilter) {
        this.memoryRepository = memoryRepository;
        this.userService = userService;
        this.locationService = locationService;
        this.fileStorageService = fileStorageService;
        this.promoFilter = promoFilter;
    }

    public List<MemoryDto> getAllMemories() {
        return memoryRepository.findAll().stream().map(MemoryDto::from).toList();
    }

    public MemoryDto getMemory(Long id) {
        return MemoryDto.from(findMemory(id));
    }

    public List<MemoryDto> getByAuthor(Long authorId) {
        return memoryRepository.findByAuthorIdOrderByCreatedAtDesc(authorId).stream()
                .map(MemoryDto::from).toList();
    }

    public List<MemoryDto> getRecent() {
        return memoryRepository.findTop10ByOrderByCreatedAtDesc().stream().map(MemoryDto::from).toList();
    }

    public List<MemoryDto> getSavedByUser(Long userId) {
        return userService.findUser(userId).getSavedPins().stream()
                .map(MemoryDto::from).toList();
    }

    @Transactional
    public void savePin(Long memoryId, Long userId) {
        AppUser user = userService.findUser(userId);
        Memory memory = findMemory(memoryId);
        // both are Sets so saving twice does nothing.
        // update both sides so the objects in memory match the database
        user.getSavedPins().add(memory);
        memory.getSavedBy().add(user);
    }

    @Transactional
    public void unsavePin(Long memoryId, Long userId) {
        AppUser user = userService.findUser(userId);
        Memory memory = findMemory(memoryId);
        user.getSavedPins().remove(memory);
        memory.getSavedBy().remove(user);
    }

    public List<MemoryDto> getByLocation(Long locationId) {
        return memoryRepository.findByLocationIdOrderByCreatedAtDesc(locationId).stream()
                .map(MemoryDto::from).toList();
    }

    public List<MemoryDto> getNearby(double lat, double lng, double radiusKm) {
        double[] box = LocationService.boundingBox(lat, lng, radiusKm);
        return memoryRepository.findByLocationLatitudeBetweenAndLocationLongitudeBetween(box[0], box[1], box[2], box[3])
                .stream().map(MemoryDto::from).toList();
    }

    @Transactional
    public MemoryDto createMemory(MemoryRequest request, Long userId) {
        validate(request);
        if (request.locationId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Location is required");
        }
        Memory memory = new Memory();
        memory.setTitle(request.title().trim());
        memory.setStory(request.story());
        memory.setYearOfMemory(request.yearOfMemory());
        memory.setCreatedAt(LocalDateTime.now());
        memory.setAuthor(userService.findUser(userId));
        memory.setLocation(locationService.findLocation(request.locationId()));
        return MemoryDto.from(memoryRepository.save(memory));
    }

    // new place + memory in one transaction, if the memory is invalid the place is not saved either
    @Transactional
    public MemoryDto pinMemory(PinRequest pin, Long userId) {
        MemoryRequest memoryRequest = new MemoryRequest(pin.title(), pin.story(), pin.yearOfMemory(), null);
        validate(memoryRequest);
        // the place name is checked too so ads can't hide there
        promoFilter.check(pin.placeName(), pin.title(), pin.story());
        Location location = locationService.saveLocation(
                new LocationRequest(pin.placeName(), pin.province(), pin.latitude(), pin.longitude()));
        return createMemory(new MemoryRequest(pin.title(), pin.story(), pin.yearOfMemory(), location.getId()), userId);
    }

    @Transactional
    public MemoryDto updateMemory(Long id, MemoryRequest request, Long userId) {
        validate(request);
        Memory memory = findMemory(id);
        checkOwner(memory, userId);
        memory.setTitle(request.title().trim());
        memory.setStory(request.story());
        memory.setYearOfMemory(request.yearOfMemory());
        if (request.locationId() != null) {
            memory.setLocation(locationService.findLocation(request.locationId()));
        }
        return MemoryDto.from(memoryRepository.save(memory));
    }

    @Transactional
    public void deleteMemory(Long id, Long userId) {
        Memory memory = findMemory(id);
        checkOwner(memory, userId);
        // remove it from everyone's saved pins first so the join table doesn't block the delete
        memory.getSavedBy().forEach(user -> user.getSavedPins().remove(memory));
        // photo rows are removed by the cascade, but the image files have to be deleted by us
        memory.getPhotos().forEach(photo -> fileStorageService.deleteImage(photo.getFileUrl()));
        memoryRepository.delete(memory);
    }

    public Memory findMemory(Long id) {
        return memoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Memory not found"));
    }

    // only the author can edit or delete their memory
    private void checkOwner(Memory memory, Long userId) {
        if (!memory.getAuthor().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You can only change your own memories");
        }
    }

    private void validate(MemoryRequest request) {
        if (request.title() == null || request.title().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        }
        if (request.story() == null || request.story().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Story is required");
        }
        if (request.yearOfMemory() != null
                && (request.yearOfMemory() < 1800 || request.yearOfMemory() > Year.now().getValue())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Year of memory is not valid");
        }
        promoFilter.check(request.title(), request.story());
    }
}
