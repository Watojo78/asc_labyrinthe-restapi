package com.gilles.labyrinthe.authentication.controllers;

import com.gilles.labyrinthe.authentication.dto.*;
import com.gilles.labyrinthe.authentication.entities.User;
import com.gilles.labyrinthe.authentication.services.AuthenticationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("auth")
@Tag(name = "Authentication", description = "Authentication API")
@RequiredArgsConstructor
@Validated
public class AuthenticationController {
    private final AuthenticationService authenticationService;

    @PostMapping("/login")
    @Operation(summary = "Connexion", description = "Authentifie un utilisateur et retourne un token JWT.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Connexion réussie", content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "401", description = "Identifiants invalides", content = @Content)
    })
    public ResponseEntity<LoginResponse> login(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Identifiants de connexion", required = true, content = @Content(schema = @Schema(implementation = LoginRequest.class)))
            @Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authenticationService.login(request));
    }

    @PostMapping("/register")
    @Operation(summary = "Inscription", description = "Crée un nouvel utilisateur et retourne un token JWT.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Inscription réussie", content = @Content(schema = @Schema(implementation = LoginResponse.class))),
            @ApiResponse(responseCode = "400", description = "Email déjà utilisé", content = @Content)
    })
    public ResponseEntity<LoginResponse> register(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Informations d'inscription", required = true, content = @Content(schema = @Schema(implementation = RegisterRequest.class)))
            @Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authenticationService.register(request));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Réinitialisation du mot de passe", description = "Envoie un email de réinitialisation du mot de passe.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email envoyé"),
            @ApiResponse(responseCode = "404", description = "Email introuvable", content = @Content)
    })
    public ResponseEntity<Void> resetPassword(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Email de l'utilisateur", required = true, content = @Content(schema = @Schema(implementation = ResetPasswordRequest.class)))
            @Valid @RequestBody ResetPasswordRequest request) {
        authenticationService.resetPassword(request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update-password")
    @Operation(summary = "Modification du mot de passe", description = "Modifie le mot de passe de l'utilisateur.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Mot de passe modifié"),
            @ApiResponse(responseCode = "401", description = "Ancien mot de passe incorrect", content = @Content),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable", content = @Content)
    })
    public ResponseEntity<Void> updatePassword(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Ancien et nouveau mot de passe", required = true, content = @Content(schema = @Schema(implementation = UpdatePasswordRequest.class)))
            @Valid @RequestBody UpdatePasswordRequest request) {
        authenticationService.updatePassword(request);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/update-profile")
    @Operation(summary = "Modification du profil", description = "Modifie les informations du profil utilisateur.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Profil modifié"),
            @ApiResponse(responseCode = "404", description = "Utilisateur introuvable", content = @Content)
    })
    public ResponseEntity<Void> updateProfile(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Nouveau nom et email", required = true, content = @Content(schema = @Schema(implementation = UpdateProfileRequest.class)))
            @Valid @RequestBody UpdateProfileRequest request) {
        authenticationService.updateProfile(request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/current")
    @Operation(summary = "Information de l'utilisateur connecté")
    public ResponseEntity<User> getCurrentUser() {
        return ResponseEntity.ok(authenticationService.getAuthenticatedUserOrElseThrow());
    }
}
