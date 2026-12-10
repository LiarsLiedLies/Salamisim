package com.cituccs.sims.controller;

import com.cituccs.sims.dto.PhotoDto;
import com.cituccs.sims.service.PhotoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/photos")
public class PhotoController {

    private final PhotoService photoService;

    public PhotoController(PhotoService photoService) {
        this.photoService = photoService;
    }

    @GetMapping
    public List<PhotoDto> getByMemory(@RequestParam Long memoryId) {
        return photoService.getByMemory(memoryId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        photoService.deletePhoto(id);
    }
}
