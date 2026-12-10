package com.cituccs.sims.controller;

import com.cituccs.sims.dto.MemoryDto;
import com.cituccs.sims.dto.PhotoDto;
import com.cituccs.sims.service.AuthService;
import com.cituccs.sims.service.PhotoService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/photos")
public class PhotoController {

    private final PhotoService photoService;
    private final AuthService authService;

    public PhotoController(PhotoService photoService, AuthService authService) {
        this.photoService = photoService;
        this.authService = authService;
    }

    @GetMapping
    public List<PhotoDto> getByMemory(@RequestParam Long memoryId) {
        return photoService.getByMemory(memoryId);
    }

    // sent as multipart form data with the fields memoryId and file
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MemoryDto upload(@RequestParam Long memoryId, @RequestParam("file") MultipartFile file,
                            HttpSession session) {
        return photoService.uploadPhoto(memoryId, file, authService.getCurrentUserId(session));
    }

    @DeleteMapping("/{id}")
    public MemoryDto delete(@PathVariable Long id, HttpSession session) {
        return photoService.deletePhoto(id, authService.getCurrentUserId(session));
    }
}
