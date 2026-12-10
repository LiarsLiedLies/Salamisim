package com.cituccs.sims.config;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.Map;

// without this a too big file gives a confusing error instead of a clear message
@RestControllerAdvice
public class UploadErrorHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> handleTooBig() {
        return ResponseEntity.badRequest().body(Map.of("message", "Photo is too big, the limit is 5 MB"));
    }
}
