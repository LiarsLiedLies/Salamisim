package com.cituccs.sims.controller;

import com.cituccs.sims.dto.MemoryDto;
import com.cituccs.sims.dto.MemoryRequest;
import com.cituccs.sims.dto.PinRequest;
import com.cituccs.sims.service.AuthService;
import com.cituccs.sims.service.MemoryService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/memories")
public class MemoryController {

    private final MemoryService memoryService;
    private final AuthService authService;

    public MemoryController(MemoryService memoryService, AuthService authService) {
        this.memoryService = memoryService;
        this.authService = authService;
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

    @GetMapping("/recent")
    public List<MemoryDto> getRecent() {
        return memoryService.getRecent();
    }

    @GetMapping("/mine")
    public List<MemoryDto> getMine(HttpSession session) {
        return memoryService.getByAuthor(authService.getCurrentUserId(session));
    }

    @GetMapping("/saved")
    public List<MemoryDto> getSaved(HttpSession session) {
        return memoryService.getSavedByUser(authService.getCurrentUserId(session));
    }

    @PostMapping("/{id}/save")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@PathVariable Long id, HttpSession session) {
        memoryService.savePin(id, authService.getCurrentUserId(session));
    }

    @DeleteMapping("/{id}/save")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsave(@PathVariable Long id, HttpSession session) {
        memoryService.unsavePin(id, authService.getCurrentUserId(session));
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
    public MemoryDto create(@RequestBody MemoryRequest request, HttpSession session) {
        return memoryService.createMemory(request, authService.getCurrentUserId(session));
    }

    @PostMapping("/pin")
    @ResponseStatus(HttpStatus.CREATED)
    public MemoryDto pin(@RequestBody PinRequest request, HttpSession session) {
        return memoryService.pinMemory(request, authService.getCurrentUserId(session));
    }

    @PutMapping("/{id}")
    public MemoryDto update(@PathVariable Long id, @RequestBody MemoryRequest request, HttpSession session) {
        return memoryService.updateMemory(id, request, authService.getCurrentUserId(session));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, HttpSession session) {
        memoryService.deleteMemory(id, authService.getCurrentUserId(session));
    }
}
