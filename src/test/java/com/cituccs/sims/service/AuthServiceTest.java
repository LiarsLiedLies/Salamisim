package com.cituccs.sims.service;

import com.cituccs.sims.entity.AppUser;
import com.cituccs.sims.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@SpringBootTest
@Transactional
class AuthServiceTest {

    @Autowired
    private AuthService authService;

    @Autowired
    private AppUserRepository userRepository;

    // we don't call google in tests, the verifier just returns fake token info
    @MockitoBean
    private GoogleTokenVerifier tokenVerifier;

    @Test
    void firstLoginCreatesUserAndSecondLoginReusesIt() {
        when(tokenVerifier.verify("token")).thenReturn(Map.of(
                "sub", "12345", "email", "juan@gmail.com", "name", "Juan dela Cruz"));

        MockHttpSession session = new MockHttpSession();
        AppUser first = authService.loginWithGoogle("token", session);
        AppUser second = authService.loginWithGoogle("token", new MockHttpSession());

        assertEquals("Juan dela Cruz", first.getUsername());
        assertEquals(first.getId(), second.getId());
        assertEquals(1, userRepository.count());
        assertEquals(first.getId(), authService.getCurrentUserId(session));
    }

    @Test
    void usernameFallsBackToEmailWhenThereIsNoName() {
        when(tokenVerifier.verify("token")).thenReturn(Map.of("sub", "999", "email", "maria@gmail.com"));

        AppUser user = authService.loginWithGoogle("token", new MockHttpSession());

        assertEquals("maria", user.getUsername());
    }

    @Test
    void notLoggedInGives401() {
        ResponseStatusException e = assertThrows(ResponseStatusException.class,
                () -> authService.getCurrentUserId(new MockHttpSession()));
        assertEquals(HttpStatus.UNAUTHORIZED, e.getStatusCode());
    }
}
