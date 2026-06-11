package com.athena.dto;

/**
 * What we send back after a successful register/login: the token plus a little
 * user info the frontend can display. The token is what the client stores.
 */
public record AuthResponse(String token, String name, String email) {
}
