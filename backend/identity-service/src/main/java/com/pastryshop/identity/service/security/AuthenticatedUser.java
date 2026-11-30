package com.pastryshop.identity.service.security;

public record AuthenticatedUser(
        Long userId,
        String email,
        String role

) {
}
