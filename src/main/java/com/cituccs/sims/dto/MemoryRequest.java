package com.cituccs.sims.dto;

// what the frontend sends when creating or editing a memory
// authorId is temporary until google login is added
public record MemoryRequest(String title, String story, Integer yearOfMemory, Long authorId, Long locationId) {
}
