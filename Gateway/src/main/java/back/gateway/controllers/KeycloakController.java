package back.gateway.controllers;

import back.gateway.models.LoginRequest;
import back.gateway.models.LogoutRequest;
import back.gateway.models.RegisterUserRequest;
import back.gateway.services.KeycloakUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class KeycloakController {

    @Autowired
    private KeycloakUserService keycloakService;

    @PostMapping("/login")
    public Mono<ResponseEntity<Map<String, Object>>> login(@RequestBody LoginRequest request) {
        return Mono.fromCallable(() -> {
            if (request == null || request.getUsername() == null || request.getPassword() == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Username y password son requeridos"));
            }
            return ResponseEntity.ok(
                    keycloakService.login(request.getUsername(), request.getPassword())
            );
        });
    }
    @PostMapping("/register")
    public Mono<ResponseEntity<Map<String, Object>>> register(
            @RequestBody RegisterUserRequest request,
            Authentication authentication) {
        return Mono.fromCallable(() -> {
            // Extraer el token JWT del usuario autenticado
            String token = null;
            if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
                Jwt jwt = (Jwt) authentication.getPrincipal();
                token = jwt.getTokenValue();
            }

            if (token == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "No se pudo obtener el token de autenticación"));
            }

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(keycloakService.registerUser(request, token));
        });
    }

    @PostMapping("/users/{username}/roles/{roleName}")
    public Mono<ResponseEntity<Map<String, String>>> assignRole(
            @PathVariable String username,
            @PathVariable String roleName,
            Authentication authentication) {
        return Mono.fromCallable(() -> {
            // Extraer el token JWT del usuario autenticado
            String token = null;
            if (authentication != null && authentication.getPrincipal() instanceof Jwt) {
                Jwt jwt = (Jwt) authentication.getPrincipal();
                token = jwt.getTokenValue();
            }

            if (token == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "No se pudo obtener el token de autenticación"));
            }

            keycloakService.assignRole(username, roleName, token);
            return ResponseEntity.ok(Map.of(
                    "message", "Rol asignado correctamente",
                    "username", username,
                    "role", roleName
            ));
        });
    }

    @PostMapping("/logout")
    public Mono<ResponseEntity<Map<String, String>>> logout(@RequestBody LogoutRequest request) {
        return Mono.fromCallable(() -> {
            if (request == null || request.getRefresh_token() == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Refresh token es requerido"));
            }
            keycloakService.logout(request.getRefresh_token());
            return ResponseEntity.ok(Map.of("message", "Sesión cerrada correctamente"));
        });
    }
}