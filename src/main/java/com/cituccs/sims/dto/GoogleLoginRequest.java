package com.cituccs.sims.dto;

// credential is the id token the google button gives the frontend
public record GoogleLoginRequest(String credential) {
}
