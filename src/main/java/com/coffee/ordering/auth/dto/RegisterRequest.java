package com.coffee.ordering.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Setter;

public record RegisterRequest (
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank @Size(min=8,message="Password must be at least 8 characters")
        String password
){
}