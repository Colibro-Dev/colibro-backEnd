package com.colibro.controller.dto;

public record InPersonUserRegistrationRequest(
        UserRegistrationRequest user,
        Long libraryId
) {
}
