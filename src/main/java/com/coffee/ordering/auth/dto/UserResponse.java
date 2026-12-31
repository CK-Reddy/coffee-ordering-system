package com.coffee.ordering.auth.dto;

import com.coffee.ordering.user.entity.Role;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role
) {
}
