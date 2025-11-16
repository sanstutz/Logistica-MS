package back.msauth.controllers;

import back.msauth.DTOs.LoginRequest;
import back.msauth.DTOs.LogoutRequest;
import back.msauth.DTOs.RegisterUserRequest;
import back.msauth.services.KeycloakUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class KeycloakController {

    private static final Logger log = LoggerFactory.getLogger(KeycloakController.class);

    @Autowired
    private KeycloakUserService keycloakService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        log.info("Recibida solicitud de login");
        log.debug("Login request: username={}", request != null ? request.getUsername() : "null");

        if (request == null || request.getUsername() == null || request.getPassword() == null) {
            log.warn("Login request inválido: request={}, username={}, password={}",
                    request != null,
                    request != null ? request.getUsername() : "null",
                    request != null && request.getPassword() != null ? "presente" : "ausente");
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Username y password son requeridos"));
        }

        log.info("Procesando login para usuario: {}", request.getUsername());

        try {
            Map<String, Object> response = keycloakService.login(request);
            log.info("Login exitoso para usuario: {}", request.getUsername());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error en login para usuario {}: {}", request.getUsername(), e.getMessage(), e);
            throw e;
        }
    }

    @PostMapping("/register/client")
    public ResponseEntity<Map<String, Object>> registerClient(
            @RequestBody RegisterUserRequest request,
            @RequestHeader("Authorization") String header) {
        log.info("Recibida solicitud de registro de cliente: {}", request != null ? request.getUsername() : "null");

        // Extraer el token JWT del usuario autenticado
        String token = keycloakService.extractToken(header);
        if (token == null) {
            log.error("No se pudo extraer el token de autenticación del header");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "No se pudo obtener el token de autenticación"));
        }

        try {
            log.debug("Token extraído exitosamente, procediendo con registro de cliente");
            Map<String, Object> response = keycloakService.registerClient(request, token);
            log.info("Cliente {} registrado exitosamente", request.getUsername());
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);
        } catch (Exception e) {
            log.error("Error al registrar cliente {}: {}", request != null ? request.getUsername() : "null", e.getMessage(), e);
            throw e;
        }
    }

    @PostMapping("/register/carrier")
    public ResponseEntity<Map<String, Object>> registerCarrier(
            @RequestBody RegisterUserRequest request,
            @RequestHeader("Authorization") String header) {
        log.info("Recibida solicitud de registro de transportista: {}", request != null ? request.getUsername() : "null");

        // Extraer el token JWT del usuario autenticado
        String token = keycloakService.extractToken(header);
        if (token == null) {
            log.error("No se pudo extraer el token de autenticación del header");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "No se pudo obtener el token de autenticación"));
        }

        try {
            log.debug("Token extraído exitosamente, procediendo con registro de transportista");
            Map<String, Object> response = keycloakService.registerCarrier(request, token);
            log.info("Transportista {} registrado exitosamente", request.getUsername());
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);
        } catch (Exception e) {
            log.error("Error al registrar transportista {}: {}", request != null ? request.getUsername() : "null", e.getMessage(), e);
            throw e;
        }
    }

    @PostMapping("/carriers")
    public ResponseEntity<Map<String, Object>> getAllCarriers(
            @RequestBody RegisterUserRequest request
    ) {
        log.info("Recibida solicitud para crear transportista directo");
        log.debug("Datos: email={}", request != null ? request.getEmail() : "null");

        try {
            Map<String, Object> response = keycloakService.createCarrier(request);
            log.info("Transportista creado exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al crear transportista: {}", e.getMessage(), e);
            throw e;
        }
    }

    @PostMapping("/clients")
    public ResponseEntity<Map<String, Object>> getAllClients(
            @RequestBody RegisterUserRequest request
    ) {
        log.info("Recibida solicitud para crear cliente directo");
        log.debug("Datos: email={}", request != null ? request.getEmail() : "null");

        try {
            Map<String, Object> response = keycloakService.createClient(request);
            log.info("Cliente creado exitosamente");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al crear cliente: {}", e.getMessage(), e);
            throw e;
        }
    }

    @PostMapping("/users/{username}/roles/{roleName}")
    public ResponseEntity<Map<String, String>> assignRole(
            @PathVariable String username,
            @PathVariable String roleName,
            @RequestHeader("Authorization") String header) {
        log.info("Recibida solicitud para asignar rol {} al usuario {}", roleName, username);

        // Extraer el token JWT del usuario autenticado
        String token = keycloakService.extractToken(header);

        if (token == null) {
            log.error("No se pudo extraer el token de autenticación del header");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "No se pudo obtener el token de autenticación"));
        }

        try {
            keycloakService.assignRole(username, roleName, token);
            log.info("Rol {} asignado correctamente al usuario {}", roleName, username);
            return ResponseEntity.ok(Map.of(
                    "message", "Rol asignado correctamente",
                    "username", username,
                    "role", roleName
            ));
        } catch (Exception e) {
            log.error("Error al asignar rol {} al usuario {}: {}", roleName, username, e.getMessage(), e);
            throw e;
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@RequestBody LogoutRequest request) {
        log.info("Recibida solicitud de logout");

        if (request == null || request.getRefresh_token() == null) {
            log.warn("Logout request inválido: refresh token ausente");
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Refresh token es requerido"));
        }

        try {
            keycloakService.logout(request.getRefresh_token());
            log.info("Logout ejecutado exitosamente");
            return ResponseEntity.ok(Map.of("message", "Sesión cerrada correctamente"));
        } catch (Exception e) {
            log.error("Error en logout: {}", e.getMessage(), e);
            throw e;
        }
    }


    @GetMapping("/keycloak-id/validate/{keycloakId}")
    public ResponseEntity<Map<String, Boolean>> validateKeycloakId(
            @PathVariable String keycloakId
    ) {
        log.info("Recibida solicitud de validación de Keycloak ID: {}", keycloakId);

        try {
            Map<String, Boolean> response = keycloakService.validateKeycloakId(keycloakId);
            log.debug("Validación de Keycloak ID completada: {}", response);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error al validar Keycloak ID {}: {}", keycloakId, e.getMessage(), e);
            throw e;
        }
    }

}
