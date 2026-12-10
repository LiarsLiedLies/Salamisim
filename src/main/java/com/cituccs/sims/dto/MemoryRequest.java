package com.cituccs.sims.dto;

// what the frontend sends when creating or editing a memory
// the author is taken from the logged in user, not from the request
public record MemoryRequest(String title, String story, Integer yearOfMemory, Long locationId) {
}
