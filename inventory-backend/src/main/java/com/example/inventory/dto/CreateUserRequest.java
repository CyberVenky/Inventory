package com.example.inventory.dto;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

@Getter
@Setter
public class CreateUserRequest {
    @NotBlank
    private String username;

    @NotBlank
    private String password;

    private String fullName;

    @Email
    private String email;
}
