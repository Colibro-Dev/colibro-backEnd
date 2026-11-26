package com.colibro.controller.dto;

import java.util.List;

public record RolePermissionsResponse(
        Long roleId,
        String roleName,
        List<PermissionItem> permissions
) {
}
