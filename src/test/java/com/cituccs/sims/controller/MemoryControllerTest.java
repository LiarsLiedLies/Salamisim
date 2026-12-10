package com.cituccs.sims.controller;

import com.cituccs.sims.entity.AppUser;
import com.cituccs.sims.repository.AppUserRepository;
import com.cituccs.sims.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// calls the real api with fake http requests
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MemoryControllerTest {

    private static final String PIN_JSON = """
            {"placeName": "Carbon Market", "province": "Cebu", "latitude": 10.292, "longitude": 123.898,
             "title": "Buying fish with lola", "story": "Every Saturday morning we went here.",
             "yearOfMemory": 2001}
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository userRepository;

    private MockHttpSession loggedIn;
    private AppUser juan;

    @BeforeEach
    void setUp() {
        juan = new AppUser();
        juan.setUsername("juan");
        juan.setEmail("juan@example.com");
        juan.setGoogleId("google-juan");
        juan.setCreatedAt(LocalDateTime.now());
        juan = userRepository.save(juan);

        // same thing the google login does after checking the token
        loggedIn = new MockHttpSession();
        loggedIn.setAttribute(AuthService.SESSION_USER_ID, juan.getId());
    }

    @Test
    void pinningWithoutLoginGives401() throws Exception {
        mockMvc.perform(post("/api/memories/pin").contentType(MediaType.APPLICATION_JSON).content(PIN_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void pinningWhenLoggedInWorksAndShowsUpNearby() throws Exception {
        mockMvc.perform(post("/api/memories/pin").session(loggedIn)
                        .contentType(MediaType.APPLICATION_JSON).content(PIN_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Buying fish with lola"))
                .andExpect(jsonPath("$.authorName").value("juan"));

        // cebu city center is less than 1 km away
        mockMvc.perform(get("/api/memories/nearby").param("lat", "10.296").param("lng", "123.899"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // but nothing near davao
        mockMvc.perform(get("/api/memories/nearby").param("lat", "7.190").param("lng", "125.455"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void publicUserInfoHasNoEmail() throws Exception {
        mockMvc.perform(get("/api/users/" + juan.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("juan"))
                .andExpect(jsonPath("$.email").doesNotExist());
    }

    @Test
    void meShowsTheLoggedInUser() throws Exception {
        mockMvc.perform(get("/api/auth/me").session(loggedIn))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("juan@example.com"));
    }

    @Test
    void promotionalPinGives400() throws Exception {
        String ad = PIN_JSON.replace("Every Saturday morning we went here.", "Order now! PM for price 09171234567");
        mockMvc.perform(post("/api/memories/pin").session(loggedIn)
                        .contentType(MediaType.APPLICATION_JSON).content(ad))
                .andExpect(status().isBadRequest());
    }
}
