package com.cituccs.sims.controller;

import com.cituccs.sims.dto.MemoryDto;
import com.cituccs.sims.dto.MemoryRequest;
import com.cituccs.sims.service.MemoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memories")
public class MemoryController {

    private final MemoryService memoryService;

    public MemoryController(MemoryService memoryService) {
        this.memoryService = memoryService;
    }

    @GetMapping
    public List<MemoryDto> getAll(@RequestParam(required = false) Long authorId,
                                  @RequestParam(required = false) Long locationId) {
        if (authorId != null) {
            return memoryService.getByAuthor(authorId);
        }
        if (locationId != null) {
            return memoryService.getByLocation(locationId);
        }
        return memoryService.getAllMemories();
    }

    @GetMapping("/{id}")
    public MemoryDto getOne(@PathVariable Long id) {
        return memoryService.getMemory(id);
    }

    @GetMapping("/nearby")
    public List<MemoryDto> getNearby(@RequestParam double lat, @RequestParam double lng,
                                     @RequestParam(defaultValue = "5") double radiusKm) {
        return memoryService.getNearby(lat, lng, radiusKm);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemoryDto create(@RequestBody MemoryRequest request) {
        return memoryService.createMemory(request);
    }

    @PutMapping("/{id}")
    public MemoryDto update(@PathVariable Long id, @RequestBody MemoryRequest request) {
        return memoryService.updateMemory(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        memoryService.deleteMemory(id);
    }
}
