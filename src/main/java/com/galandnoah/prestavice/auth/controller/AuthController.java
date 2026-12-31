package com.galandnoah.prestavice.auth.controller;

import com.galandnoah.prestavice.auth.dto.*;
import com.galandnoah.prestavice.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping(path = "/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Auth API")
@Slf4j
public class AuthController {
    private final AuthService authService;
    // REGISTER
    @Operation(summary = "Inscription")
    @PostMapping(path = "/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.
                status(201)
                .body(authService.register(request));
    }

    // LOGIN
    @Operation(summary = "Login")
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("POST /api/v1/auth/login");
        return ResponseEntity.ok(authService.login(request));
    }


    @Operation(summary = "Get logged user")
    @GetMapping("/user")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<UserResponse> getUser() {
        return ResponseEntity.ok(authService.getUser());
    }

    @GetMapping
    @Operation(summary = "Récupérer tous les utilisateurs")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        log.info("GET /api/v1/users - récupération de tous les utilisateurs");
        return ResponseEntity.ok(authService.getAllUsers());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un utilisateur par id")
    public ResponseEntity<UserResponse> getById(@PathVariable long id) {
        log.info("GET /api/v1/users/{} - récupération par id", id);
        return ResponseEntity.ok(authService.getUserById(id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour le profil d'un utilisateur")
    public ResponseEntity<UserResponse> update(
            @PathVariable long id,
            @Valid @RequestBody UpdateUserRequest request) {
        log.info("PUT /api/v1/users/{} - mise à jour du profil", id);
        return ResponseEntity.ok(authService.update(id, request));
    }

    @PatchMapping("/{id}/password")
    @Operation(summary = "Changer le mot de passe d'un utilisateur")
    public ResponseEntity<Void> changePassword(
            @PathVariable long id,
            @Valid @RequestBody ChangePasswordRequest request) {
        log.info("PATCH /api/v1/users/{}/password - changement de mot de passe", id);
        authService.changePassword(id, request);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Désactiver un compte utilisateur")
    public ResponseEntity<Void> deactivate(@PathVariable  long id) {
        log.info("PATCH /api/v1/users/{}/deactivate - désactivation", id);
        authService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer définitivement un utilisateur")
    public ResponseEntity<Void> delete(@PathVariable  long id) {
        log.info("DELETE /api/v1/users/{} - suppression", id);
        authService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
