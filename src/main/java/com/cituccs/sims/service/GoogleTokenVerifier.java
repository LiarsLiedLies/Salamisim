package com.cituccs.sims.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

// asks google to check the id token, google also checks the signature and expiry for us
@Service
public class GoogleTokenVerifier {

    private static final String TOKEN_INFO_URL = "https://oauth2.googleapis.com/tokeninfo?id_token={token}";

    private final RestClient restClient = RestClient.create();

    @Value("${google.client-id}")
    private String clientId;

    public Map<String, Object> verify(String idToken) {
        if (idToken == null || idToken.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Missing google credential");
        }

        Map<String, Object> info;
        try {
            info = restClient.get().uri(TOKEN_INFO_URL, idToken).retrieve().body(Map.class);
        } catch (RestClientException e) {
            // google answers 400 when the token is fake or expired
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid google token");
        }

        if (info == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid google token");
        }
        // the token has to be made for our app, not some other app's token
        if (!clientId.equals(info.get("aud"))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token is not for this app");
        }
        String issuer = String.valueOf(info.get("iss"));
        if (!issuer.equals("accounts.google.com") && !issuer.equals("https://accounts.google.com")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token is not from google");
        }
        if (!"true".equals(String.valueOf(info.get("email_verified")))) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google email is not verified");
        }
        return info;
    }
}
