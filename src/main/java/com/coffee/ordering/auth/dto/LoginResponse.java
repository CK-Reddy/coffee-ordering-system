package com.coffee.ordering.auth.dto;

import com.coffee.ordering.user.entity.Role;

public record LoginResponse(
        String token,
        Long id,
        String name,
        String email,
        Role role
) {
}
