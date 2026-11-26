package com.colibro.controller;

import com.colibro.model.User;
import com.colibro.service.LibraryUserQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bibliotecas/{libraryId}/usuarios")
@RequiredArgsConstructor
public class LibraryUserController {

    private final LibraryUserQueryService queryService;

    @GetMapping
    @PreAuthorize("@roleAccess.canManageLibrary(authentication, #libraryId)")
    public ResponseEntity<List<User>> listarUsuariosConActividad(@PathVariable Long libraryId) {
        return ResponseEntity.ok(queryService.listReadersWithActivity(libraryId));
    }
}
