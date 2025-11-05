package back.gateway.services;

import back.gateway.config.KeycloakConfig;
import back.gateway.models.RegisterUserRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.*;

@Service
public class KeycloakUserService {
    @Autowired
    private RestClient keycloakRestClient;
    @Autowired
    private KeycloakConfig keycloakConfig;

    public Map<String, Object> login(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Username y password son requeridos");
        }

        String formBody = "client_id=" + keycloakConfig.getClientId() +
                "&client_secret=" + keycloakConfig.getClientSecret() +
                "&grant_type=password" +
                "&username=" + username +
                "&password=" + password;

        try {
            Map<String, Object> response = keycloakRestClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/token", keycloakConfig.getRealm())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formBody)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (response == null) {
                throw new RuntimeException("Error al obtener token de Keycloak");
            }
            return response;
        } catch (RestClientException e) {
            throw new RuntimeException("Credenciales inválidas o error al conectar con Keycloak", e);
        }
    }

    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new IllegalArgumentException("Refresh token es requerido");
        }

        String formBody = "client_id=" + keycloakConfig.getClientId() +
                "&client_secret=" + keycloakConfig.getClientSecret() +
                "&refresh_token=" + refreshToken;

        try {
            keycloakRestClient.post()
                    .uri("/realms/{realm}/protocol/openid-connect/logout", keycloakConfig.getRealm())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(formBody)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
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

        try {
            var response = keycloakRestClient.post()
                    .uri("/admin/realms/{realm}/users", keycloakConfig.getRealm())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + adminToken)
                    .body(user)
                    .retrieve()
                    .toBodilessEntity();

            // Obtener el ID del usuario recién creado desde el header "Location"
            String location = response.getHeaders().getFirst("Location");
            if (location == null || !location.contains("/users/")) {
                throw new RuntimeException("No se pudo obtener el ID del usuario creado en Keycloak");
            }

            String keycloakId = location.substring(location.lastIndexOf('/') + 1);

            // Crear cliente en microservicio de solicitudes
            Map<String, Object> clienteResponse = createClienteInSolicitudesService(request, keycloakId);

            return Map.of(
                    "message", "Usuario y Cliente creados correctamente",
                    "keycloakId", keycloakId,
                    "cliente", clienteResponse != null ? clienteResponse : Map.of()
            );
        } catch (RestClientException e) {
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

            return solicitudesClient.post()
                    .uri("/api/clientes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(clienteBody)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
        } catch (RestClientException e) {
            // Log del error pero no fallar todo el proceso
            System.err.println("Advertencia: No se pudo crear cliente en servicio de solicitudes: " + e.getMessage());
            return null;
        }
    }

    public void assignRole(String username, String roleName, String adminToken) {
        if (username == null || username.isBlank() || roleName == null || roleName.isBlank()) {
            throw new IllegalArgumentException("Username y roleName son requeridos");
        }

        // Buscar usuario
        List<Map<String, Object>> users = keycloakRestClient.get()
                .uri("/admin/realms/{realm}/users?username={username}",
                        keycloakConfig.getRealm(), username)
                .header("Authorization", "Bearer " + adminToken)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (users == null || users.isEmpty()) {
            throw new RuntimeException("Usuario no encontrado: " + username);
        }

        String userId = (String) users.getFirst().get("id");
        if (userId == null) {
            throw new RuntimeException("No se pudo obtener el ID del usuario");
        }

        // Obtener rol
        Map<String, Object> role = keycloakRestClient.get()
                .uri("/admin/realms/{realm}/roles/{roleName}",
                        keycloakConfig.getRealm(), roleName)
                .header("Authorization", "Bearer " + adminToken)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});

        if (role == null) {
            throw new RuntimeException("Rol no encontrado: " + roleName);
        }

        // Asignar rol
        try {
            keycloakRestClient.post()
                    .uri("/admin/realms/{realm}/users/{userId}/role-mappings/realm",
                            keycloakConfig.getRealm(), userId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + adminToken)
                    .body(List.of(role))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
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
}