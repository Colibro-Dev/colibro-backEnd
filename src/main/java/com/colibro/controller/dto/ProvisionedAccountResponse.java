package com.colibro.controller.dto;

import java.util.List;

public record ProvisionedAccountResponse(
        Long userId,
        Long roleId,
        String email,
        String state,
        List<Long> assignedLibraryIds
) {
}
