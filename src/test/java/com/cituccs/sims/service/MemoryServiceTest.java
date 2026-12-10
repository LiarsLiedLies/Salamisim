package com.cituccs.sims.service;

import com.cituccs.sims.dto.MemoryDto;
import com.cituccs.sims.dto.MemoryRequest;
import com.cituccs.sims.dto.PinRequest;
import com.cituccs.sims.entity.AppUser;
import com.cituccs.sims.entity.Location;
import com.cituccs.sims.repository.AppUserRepository;
import com.cituccs.sims.repository.LocationRepository;
import com.cituccs.sims.repository.MemoryRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.Year;

import static org.junit.jupiter.api.Assertions.*;

// runs against the h2 test database, @Transactional rolls everything back after each test
@SpringBootTest
@Transactional
class MemoryServiceTest {

    @Autowired
    private MemoryService memoryService;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private LocationRepository locationRepository;

    @Autowired
    private MemoryRepository memoryRepository;

    @Autowired
    private EntityManager entityManager;

    private AppUser juan;
    private AppUser maria;
    private Location colon;

    @BeforeEach
    void setUp() {
        juan = saveUser("juan");
        maria = saveUser("maria");

        colon = new Location();
        colon.setPlaceName("Colon Street");
        colon.setProvince("Cebu");
        colon.setLatitude(10.296);
        colon.setLongitude(123.899);
        colon = locationRepository.save(colon);
    }

    @Test
    void createMemorySetsAuthorAndLocation() {
        MemoryDto memory = memoryService.createMemory(request("Sine sa Colon", 1995), juan.getId());

        assertNotNull(memory.id());
        assertEquals(juan.getId(), memory.authorId());
        assertEquals("Colon Street", memory.location().placeName());
        assertNotNull(memory.createdAt());
    }

    @Test
    void blankTitleIsRejected() {
        MemoryRequest blank = new MemoryRequest("   ", "a story", null, colon.getId());
        assertStatus(HttpStatus.BAD_REQUEST, () -> memoryService.createMemory(blank, juan.getId()));
    }

    @Test
    void futureYearIsRejected() {
        int nextYear = Year.now().getValue() + 1;
        assertStatus(HttpStatus.BAD_REQUEST,
                () -> memoryService.createMemory(request("Title", nextYear), juan.getId()));
    }

    @Test
    void missingLocationIsRejected() {
        MemoryRequest noLocation = new MemoryRequest("Title", "a story", null, null);
        assertStatus(HttpStatus.BAD_REQUEST, () -> memoryService.createMemory(noLocation, juan.getId()));
    }

    @Test
    void promotionalMemoryIsRejected() {
        MemoryRequest ad = new MemoryRequest("Lumpia for sale", "Order now! PM for price 09171234567", null,
                colon.getId());
        assertStatus(HttpStatus.BAD_REQUEST, () -> memoryService.createMemory(ad, juan.getId()));
    }

    @Test
    void onlyTheAuthorCanEditOrDelete() {
        MemoryDto memory = memoryService.createMemory(request("Juan's memory", null), juan.getId());

        assertStatus(HttpStatus.FORBIDDEN,
                () -> memoryService.updateMemory(memory.id(), request("Changed", null), maria.getId()));
        assertStatus(HttpStatus.FORBIDDEN, () -> memoryService.deleteMemory(memory.id(), maria.getId()));

        MemoryDto updated = memoryService.updateMemory(memory.id(), request("Changed", null), juan.getId());
        assertEquals("Changed", updated.title());
    }

    @Test
    void savingTwiceOnlySavesOnce() {
        MemoryDto memory = memoryService.createMemory(request("Title", null), juan.getId());

        memoryService.savePin(memory.id(), maria.getId());
        memoryService.savePin(memory.id(), maria.getId());
        assertEquals(1, memoryService.getSavedByUser(maria.getId()).size());

        memoryService.unsavePin(memory.id(), maria.getId());
        assertEquals(0, memoryService.getSavedByUser(maria.getId()).size());
    }

    @Test
    void deletingASavedMemoryRemovesItFromSavedPins() {
        MemoryDto memory = memoryService.createMemory(request("Title", null), juan.getId());
        memoryService.savePin(memory.id(), maria.getId());
        // write to the database and forget the cached objects, like a new request would
        entityManager.flush();
        entityManager.clear();

        memoryService.deleteMemory(memory.id(), juan.getId());
        entityManager.flush();
        entityManager.clear();

        assertFalse(memoryRepository.existsById(memory.id()));
        assertEquals(0, memoryService.getSavedByUser(maria.getId()).size());
    }

    @Test
    void pinCreatesPlaceAndMemoryTogether() {
        PinRequest pin = new PinRequest("Old Magnolia Plant", "Metro Manila", 14.615, 121.033,
                "Ice cream days", "We lined up for ice cream every summer.", 1990);

        MemoryDto memory = memoryService.pinMemory(pin, juan.getId());

        assertEquals("Old Magnolia Plant", memory.location().placeName());
        assertEquals(2, locationRepository.count());
    }

    @Test
    void pinOutsideThePhilippinesIsRejected() {
        PinRequest pin = new PinRequest("Marina Bay", "Singapore", 1.283, 103.860,
                "Trip", "A trip abroad.", 2010);

        assertStatus(HttpStatus.BAD_REQUEST, () -> memoryService.pinMemory(pin, juan.getId()));
        assertEquals(1, locationRepository.count());
    }

    private AppUser saveUser(String username) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setGoogleId("google-" + username);
        user.setCreatedAt(LocalDateTime.now());
        return userRepository.save(user);
    }

    private MemoryRequest request(String title, Integer year) {
        return new MemoryRequest(title, "We used to go here as kids.", year, colon.getId());
    }

    private void assertStatus(HttpStatus expected, Runnable action) {
        ResponseStatusException e = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(expected, e.getStatusCode());
    }
}
