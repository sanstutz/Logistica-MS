package back.msauth.controllers;

import back.msauth.DTOs.LoginRequest;
import back.msauth.DTOs.LogoutRequest;
import back.msauth.DTOs.RegisterUserRequest;
import back.msauth.services.KeycloakUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class KeycloakController {

    @Autowired
    private KeycloakUserService keycloakService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        if (request == null || request.getUsername() == null || request.getPassword() == null) {
            System.out.println("Login request inválido: " + request);
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Username y password son requeridos"));
        }
        System.out.println("Procesando login para usuario: " + request.getUsername());
        return ResponseEntity.ok(
                keycloakService.login(request)
        );
    }

    @PostMapping("/register/client")
    public ResponseEntity<Map<String, Object>> registerClient(
            @RequestBody RegisterUserRequest request,
            @RequestHeader("Authorization") String header) {
        // Extraer el token JWT del usuario autenticado
        String token = keycloakService.extractToken(header);
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "No se pudo obtener el token de autenticación"));
        }
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(keycloakService.registerClient(request, token));
    }

    @PostMapping("/register/carrier")
    public ResponseEntity<Map<String, Object>> registerCarrier(
            @RequestBody RegisterUserRequest request,
            @RequestHeader("Authorization") String header) {
        // Extraer el token JWT del usuario autenticado
        String token = keycloakService.extractToken(header);
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "No se pudo obtener el token de autenticación"));
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(keycloakService.registerCarrier(request, token));
    }

    @PostMapping("/carriers")
    public ResponseEntity<Map<String, Object>> getAllCarriers(
            @RequestBody RegisterUserRequest request
    ) {
        return ResponseEntity.ok(
                keycloakService.createCarrier(request)
        );
    }

    @PostMapping("/clients")
    public ResponseEntity<Map<String, Object>> getAllClients(
            @RequestBody RegisterUserRequest request
    ) {
        return ResponseEntity.ok(
                keycloakService.createClient(request)
        );
    }

    @PostMapping("/users/{username}/roles/{roleName}")
    public ResponseEntity<Map<String, String>> assignRole(
            @PathVariable String username,
            @PathVariable String roleName,
            @RequestHeader("Authorization") String header) {
        // Extraer el token JWT del usuario autenticado
        String token = keycloakService.extractToken(header);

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
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestBody LogoutRequest request) {
        if (request == null || request.getRefresh_token() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Refresh token es requerido"));
        }
        keycloakService.logout(request.getRefresh_token());
        return ResponseEntity.ok(Map.of("message", "Sesión cerrada correctamente"));
    }


    @GetMapping("/keycloak-id/validate/{keycloakId}")
    public ResponseEntity<Map<String, Boolean>> validateKeycloakId(
            @PathVariable String keycloakId
    ) {
        return ResponseEntity.ok(keycloakService.validateKeycloakId(keycloakId));
    }

}
