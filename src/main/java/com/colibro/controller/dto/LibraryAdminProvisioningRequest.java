package com.colibro.controller.dto;

import java.util.List;

public record LibraryAdminProvisioningRequest(
        UserRegistrationRequest user,
        List<Long> libraryIds
) {
}
