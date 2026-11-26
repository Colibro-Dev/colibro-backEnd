package com.colibro.controller.dto;

public record FuncionarioProvisioningRequest(
        UserRegistrationRequest user,
        Long libraryId
) {
}
