package back.msauth.services;

import back.msauth.DTOs.LoginRequest;
import back.msauth.config.KeycloakConfig;
import back.msauth.DTOs.RegisterUserRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class KeycloakUserService {

    private static final Logger log = LoggerFactory.getLogger(KeycloakUserService.class);

    @Autowired
    private RestClient keycloakRestClient;
    @Autowired
    private KeycloakConfig keycloakConfig;

    /**
     * Obtiene un token de administrador usando client credentials
     */
    private String getAdminToken() {
        String formBody = "client_id=" + urlEncode(keycloakConfig.getClientId()) +
                "&client_secret=" + urlEncode(keycloakConfig.getClientSecret()) +
                "&grant_type=client_credentials";

        log.debug("Obteniendo token de administrador para client_id: {}", keycloakConfig.getClientId());

        try {
            Map<String, Object> response = keycloakRestClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/token", keycloakConfig.getRealm())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formBody)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            if (response == null || !response.containsKey("access_token")) {
                throw new RuntimeException("No se pudo obtener el access_token de administrador");
            }

            String token = (String) response.get("access_token");
            log.debug("Token de administrador obtenido exitosamente");
            return token;
        } catch (RestClientException e) {
            log.error("Error al obtener token de administrador: {}", e.getMessage(), e);
            throw new RuntimeException("Error al obtener token de administrador: " + e.getMessage(), e);
        }
    }

    public Map<String, Object> login(LoginRequest loginRequest) {
        if (loginRequest == null) {
            throw new IllegalArgumentException("LoginRequest no puede ser null");
        }
        if (loginRequest.getUsername() == null || loginRequest.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username es requerido");
        }
        if (loginRequest.getPassword() == null || loginRequest.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password es requerido");
        }

        // Construir form body con codificación URL segura
        String formBody = "client_id=" + urlEncode(keycloakConfig.getClientId()) +
                "&client_secret=" + urlEncode(keycloakConfig.getClientSecret()) +
                "&grant_type=password" +
                "&username=" + urlEncode(loginRequest.getUsername()) +
                "&password=" + urlEncode(loginRequest.getPassword());

        log.info("Intentando login para usuario: {} con client_id: {}",
                loginRequest.getUsername(), keycloakConfig.getClientId());
        log.debug("URL Token: {}/realms/{}/protocol/openid-connect/token",
                keycloakConfig.getServerUrl(), keycloakConfig.getRealm());

        try {
            Map<String, Object> response = keycloakRestClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/token", keycloakConfig.getRealm())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formBody)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(), (request, responseError) -> {
                        String errorBody = new String(responseError.getBody().readAllBytes(), StandardCharsets.UTF_8);
                        log.error("Error 4xx al hacer login: Status={}, Body={}",
                                responseError.getStatusCode(), errorBody);
                        throw new RuntimeException("Error de autenticación: " + errorBody);
                    })
                    .onStatus(status -> status.is5xxServerError(), (request, responseError) -> {
                        String errorBody = new String(responseError.getBody().readAllBytes(), StandardCharsets.UTF_8);
                        log.error("Error 5xx de Keycloak: Status={}, Body={}",
                                responseError.getStatusCode(), errorBody);
                        throw new RuntimeException("Error del servidor Keycloak: " + errorBody);
                    })
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            if (response == null) {
                throw new RuntimeException("Error al obtener token de Keycloak - respuesta vacía");
            }

            log.info("Login exitoso para usuario: {}", loginRequest.getUsername());
            return response;
        } catch (RestClientException e) {
            log.error("Error en login para usuario {}: {}", loginRequest.getUsername(), e.getMessage(), e);
            throw new RuntimeException("Credenciales inválidas o error al conectar con Keycloak: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error inesperado en login: {}", e.getMessage(), e);
            throw new RuntimeException("Error inesperado durante el login: " + e.getMessage(), e);
        }
    }

    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new IllegalArgumentException("Refresh token es requerido");
        }

        String formBody = "client_id=" + urlEncode(keycloakConfig.getClientId()) +
                "&client_secret=" + urlEncode(keycloakConfig.getClientSecret()) +
                "&refresh_token=" + urlEncode(refreshToken);

        try {
            keycloakRestClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/logout", keycloakConfig.getRealm())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formBody)
                    .retrieve()
                    .toBodilessEntity();

            log.info("Logout exitoso");
        } catch (RestClientException e) {
            log.error("Error al cerrar sesión: {}", e.getMessage(), e);
            throw new RuntimeException("Error al cerrar sesión en Keycloak", e);
        }
    }

    public Map<String, Object> registerUser(RegisterUserRequest request, String adminToken) {
        validateRegisterRequest(request);

        Map<String, Object> user = new HashMap<>();
        user.put("username", request.getUsername());
        user.put("email", request.getEmail());
        user.put("firstName", request.getNombre());
        user.put("lastName", request.getApellido());
        user.put("enabled", true);
        user.put("credentials", List.of(Map.of(
                "type", "password",
                "value", request.getPassword(),
                "temporary", false
        )));

        log.info("Registrando usuario: {} con email: {}", request.getUsername(), request.getEmail());

        try {
            ResponseEntity<Void> response = keycloakRestClient.post()
                    .uri("/admin/realms/{realm}/users", keycloakConfig.getRealm())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + adminToken)
                    .body(user)
                    .retrieve()
                    .toBodilessEntity();

            String location = response.getHeaders().getFirst("Location");
            if (location == null || !location.contains("/users/")) {
                throw new RuntimeException("No se pudo obtener el ID del usuario creado en Keycloak");
            }

            String keycloakId = location.substring(location.lastIndexOf('/') + 1);
            log.info("Usuario registrado exitosamente en Keycloak con ID: {}", keycloakId);

            Map<String, Object> clienteResponse = createClienteInSolicitudesService(request, keycloakId);

            return Map.of(
                    "message", "Usuario y Cliente creados correctamente",
                    "keycloakId", keycloakId,
                    "cliente", clienteResponse != null ? clienteResponse : Map.of()
            );
        } catch (RestClientException e) {
            log.error("Error al registrar usuario: {}", e.getMessage(), e);
            throw new RuntimeException("Error al registrar usuario: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> createClienteInSolicitudesService(RegisterUserRequest request, String keycloakId) {
        try {
            RestClient solicitudesClient = RestClient.builder()
                    .baseUrl("http://solicitudes-service:8081")
                    .build();

            Map<String, Object> clienteBody = new HashMap<>();
            clienteBody.put("nombre", request.getNombre());
            clienteBody.put("apellido", request.getApellido());
            clienteBody.put("email", request.getEmail());
            clienteBody.put("telefono", request.getTelefono());
            clienteBody.put("razonSocial", request.getRazonSocial());
            clienteBody.put("keycloakId", keycloakId);

            Map<String, Object> response = solicitudesClient.post()
                    .uri("/api/clientes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(clienteBody)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            log.info("Cliente creado exitosamente en servicio de solicitudes");
            return response;
        } catch (RestClientException e) {
            log.warn("Advertencia: No se pudo crear cliente en servicio de solicitudes: {}", e.getMessage());
            return null;
        }
    }

    public void assignRole(String username, String roleName, String adminToken) {
        if (username == null || username.isBlank() || roleName == null || roleName.isBlank()) {
            throw new IllegalArgumentException("Username y roleName son requeridos");
        }
        if (adminToken == null || adminToken.isBlank()) {
            throw new IllegalArgumentException("Admin token es requerido");
        }

        try {
            List<Map<String, Object>> users = keycloakRestClient.get()
                    .uri("/admin/realms/{realm}/users?username={username}",
                            keycloakConfig.getRealm(), username)
                    .header("Authorization", "Bearer " + adminToken)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});

            if (users == null || users.isEmpty()) {
                throw new RuntimeException("Usuario no encontrado: " + username);
            }

            String userId = (String) users.get(0).get("id");
            if (userId == null) {
                throw new RuntimeException("No se pudo obtener el ID del usuario");
            }

            Map<String, Object> role = keycloakRestClient.get()
                    .uri("/admin/realms/{realm}/roles/{roleName}",
                            keycloakConfig.getRealm(), roleName)
                    .header("Authorization", "Bearer " + adminToken)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            if (role == null) {
                throw new RuntimeException("Rol no encontrado: " + roleName);
            }

            keycloakRestClient.post()
                    .uri("/admin/realms/{realm}/users/{userId}/role-mappings/realm",
                            keycloakConfig.getRealm(), userId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + adminToken)
                    .body(List.of(role))
                    .retrieve()
                    .toBodilessEntity();

            log.info("Rol {} asignado exitosamente al usuario {}", roleName, username);
        } catch (RestClientException e) {
            log.error("Error al asignar rol {} al usuario {}: {}", roleName, username, e.getMessage(), e);
            throw new RuntimeException("Error al asignar rol: " + e.getMessage(), e);
        }
    }

    private void validateRegisterRequest(RegisterUserRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Request no puede ser null");
        }
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username es requerido");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("Password es requerido");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email es requerido");
        }
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            throw new IllegalArgumentException("Nombre es requerido");
        }
        if (request.getApellido() == null || request.getApellido().isBlank()) {
            throw new IllegalArgumentException("Apellido es requerido");
        }
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
