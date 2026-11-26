package com.colibro.controller.dto;

/** Permission hint for the frontend. It does not enforce access to API operations. */
public record PermissionItem(String code, String module, String action, String scope) {
}
