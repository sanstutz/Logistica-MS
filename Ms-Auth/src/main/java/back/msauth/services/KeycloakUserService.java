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
    @Autowired
    private RestClient solicitudesRestClient;
    @Autowired
    private RestClient flotaRestClient;


    public Map<String, Object> login(LoginRequest loginRequest) {
        log.debug("Iniciando proceso de login");

        if (loginRequest == null) {
            log.error("LoginRequest es null");
            throw new IllegalArgumentException("LoginRequest no puede ser null");
        }
        if (loginRequest.getUsername() == null || loginRequest.getUsername().isBlank()) {
            log.error("Username vacío o null en LoginRequest");
            throw new IllegalArgumentException("Username es requerido");
        }
        if (loginRequest.getPassword() == null || loginRequest.getPassword().isBlank()) {
            log.error("Password vacío o null para usuario: {}", loginRequest.getUsername());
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
                log.error("Respuesta vacía de Keycloak para usuario: {}", loginRequest.getUsername());
                throw new RuntimeException("Error al obtener token de Keycloak - respuesta vacía");
            }

            log.info("Login exitoso para usuario: {}", loginRequest.getUsername());
            log.debug("Token obtenido exitosamente para usuario: {}", loginRequest.getUsername());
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
        log.debug("Iniciando proceso de logout");

        if (refreshToken == null || refreshToken.isBlank()) {
            log.error("Refresh token vacío o null en logout");
            throw new IllegalArgumentException("Refresh token es requerido");
        }

        log.info("Ejecutando logout con refresh token");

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

    public String registerUser(RegisterUserRequest request, String adminToken){
        log.debug("Iniciando registro de usuario en Keycloak");
        log.info("Registrando nuevo usuario: {}", request.getUsername());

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

        log.debug("Datos del usuario preparados: username={}, email={}", request.getUsername(), request.getEmail());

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
                log.error("No se pudo obtener el Location header de la respuesta de Keycloak");
                throw new RuntimeException("No se pudo obtener el ID del usuario creado en Keycloak");
            }

            String keycloakId = location.substring(location.lastIndexOf('/') + 1);
            log.info("Usuario {} registrado exitosamente en Keycloak con ID: {}", request.getUsername(), keycloakId);
            log.debug("Location header: {}", location);

            return keycloakId;

        } catch (RestClientException e) {
            log.error("Error al registrar usuario {} en Keycloak: {}", request.getUsername(), e.getMessage(), e);
            throw new RuntimeException("Error al registrar usuario: " + e.getMessage(), e);
        }

    }


    public Map<String, Object> registerClient(RegisterUserRequest request, String adminToken) {
        log.info("Iniciando registro de cliente: {}", request.getUsername());

        try {
            String keycloakId = registerUser(request, adminToken);
            log.debug("Usuario registrado, procediendo a crear cliente en servicio de solicitudes");

            Map<String, Object> clienteResponse = createClienteInSolicitudesService(request, keycloakId);

            if (clienteResponse != null) {
                log.info("Cliente {} registrado exitosamente en ambos sistemas", request.getUsername());
            } else {
                log.warn("Usuario {} registrado en Keycloak pero falló la creación en servicio de solicitudes", request.getUsername());
            }

            return Map.of(
                    "message", "Usuario y Cliente creados correctamente",
                    "keycloakId", keycloakId,
                    "cliente", clienteResponse != null ? clienteResponse : Map.of()
            );
        } catch (Exception e) {
            log.error("Error en registerClient para usuario {}: {}", request.getUsername(), e.getMessage(), e);
            throw e;
        }
    }

    public Map<String, Object> registerCarrier(RegisterUserRequest request, String adminToken){
        log.info("Iniciando registro de transportista: {}", request.getUsername());

        try {
            String keycloakId = registerUser(request, adminToken);
            log.debug("Usuario registrado, procediendo a crear transportista en servicio de flota");

            Map<String, Object> carrierResponse = createCarrierInFlotaService(request, keycloakId);

            if (carrierResponse != null) {
                log.info("Transportista {} registrado exitosamente en ambos sistemas", request.getUsername());
            } else {
                log.warn("Usuario {} registrado en Keycloak pero falló la creación en servicio de flota", request.getUsername());
            }

            return Map.of(
                    "message", "Usuario y Transportista creados correctamente",
                    "keycloakId", keycloakId,
                    "transportista", carrierResponse != null ? carrierResponse : Map.of()
            );
        } catch (Exception e) {
            log.error("Error en registerCarrier para usuario {}: {}", request.getUsername(), e.getMessage(), e);
            throw e;
        }

    }

    public Map<String, Object> createCarrier(RegisterUserRequest request) {
        log.debug("Creando transportista (sin Keycloak): dni={}", request.getDni());

        try {
            Map<String, Object> carrierBody = new HashMap<>();
            carrierBody.put("dni", request.getDni());
            carrierBody.put("nombre", request.getNombre());
            carrierBody.put("apellido", request.getApellido());
            carrierBody.put("email", request.getEmail());
            carrierBody.put("telefono", request.getTelefono());
            carrierBody.put("keycloakId", "37e54080-19fc-47be-9c0d-3b519c0c8445");

            log.info("Enviando solicitud para crear transportista en servicio de flota");

            Map<String, Object> response = flotaRestClient.post()
                    .uri("/api/trasnportistas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(carrierBody)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            log.info("Transportista creado exitosamente: email={}", request.getEmail());
            return response;
        } catch (RestClientException e) {
            log.error("Error al crear transportista en servicio de flota: {}", e.getMessage(), e);
            return null;

        }
    }

    private Map<String, Object> createCarrierInFlotaService(RegisterUserRequest request, String keycloakId) {
        log.debug("Creando transportista en servicio de flota con keycloakId: {}", keycloakId);

        try {
            Map<String, Object> carrierBody = new HashMap<>();
            carrierBody.put("dni", request.getDni());
            carrierBody.put("nombre", request.getNombre());
            carrierBody.put("apellido", request.getApellido());
            carrierBody.put("email", request.getEmail());
            carrierBody.put("telefono", request.getTelefono());
            carrierBody.put("keycloakId", keycloakId);

            log.info("Enviando solicitud al servicio de flota para crear transportista: email={}", request.getEmail());

            Map<String, Object> response = flotaRestClient.post()
                    .uri("/api/transportistas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(carrierBody)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            log.info("Transportista creado exitosamente en servicio de flota: email={}", request.getEmail());
            log.debug("Respuesta del servicio de flota: {}", response);
            return response;
        } catch (RestClientException e) {
            log.error("Error al crear transportista en servicio de flota para keycloakId {}: {}",
                    keycloakId, e.getMessage(), e);
            return null;

        }
    }



    public Map<String, Object> createClient(RegisterUserRequest request) {
        log.debug("Creando cliente (sin Keycloak): email={}", request.getEmail());

        try {
            Map<String, Object> clienteBody = new HashMap<>();
            clienteBody.put("nombre", request.getNombre());
            clienteBody.put("apellido", request.getApellido());
            clienteBody.put("email", request.getEmail());
            clienteBody.put("telefono", request.getTelefono());
            clienteBody.put("razonSocial", request.getRazonSocial());
            clienteBody.put("keycloakId", "47ad2525-e584-4125-9311-533d6f8659c5");

            log.info("Enviando solicitud para crear cliente en servicio de solicitudes");

            Map<String, Object> response = solicitudesRestClient.post()
                    .uri("/api/clientes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(clienteBody)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            log.info("Cliente creado exitosamente: email={}", request.getEmail());
            return response;
        } catch (RestClientException e) {
            log.error("Error al crear cliente en servicio de solicitudes: {}", e.getMessage(), e);
            return null;
        }
    }

    private Map<String, Object> createClienteInSolicitudesService(RegisterUserRequest request, String keycloakId) {
        log.debug("Creando cliente en servicio de solicitudes con keycloakId: {}", keycloakId);

        try {
            Map<String, Object> clienteBody = new HashMap<>();
            clienteBody.put("nombre", request.getNombre());
            clienteBody.put("apellido", request.getApellido());
            clienteBody.put("email", request.getEmail());
            clienteBody.put("telefono", request.getTelefono());
            clienteBody.put("razonSocial", request.getRazonSocial());
            clienteBody.put("keycloakId", keycloakId);

            log.info("Enviando solicitud al servicio de solicitudes para crear cliente: email={}", request.getEmail());

            Map<String, Object> response = solicitudesRestClient.post()
                    .uri("/api/clientes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(clienteBody)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            log.info("Cliente creado exitosamente en servicio de solicitudes: email={}", request.getEmail());
            log.debug("Respuesta del servicio de solicitudes: {}", response);
            return response;
        } catch (RestClientException e) {
            log.error("Error al crear cliente en servicio de solicitudes para keycloakId {}: {}",
                    keycloakId, e.getMessage(), e);
            return null;
        }
    }

    public void assignRole(String username, String roleName, String adminToken) {
        log.info("Asignando rol {} al usuario {}", roleName, username);

        if (username == null || username.isBlank() || roleName == null || roleName.isBlank()) {
            log.error("Username o roleName vacío: username={}, roleName={}", username, roleName);
            throw new IllegalArgumentException("Username y roleName son requeridos");
        }
        if (adminToken == null || adminToken.isBlank()) {
            log.error("Admin token vacío al intentar asignar rol");
            throw new IllegalArgumentException("Admin token es requerido");
        }

        try {
            log.debug("Buscando usuario {} en Keycloak", username);
            List<Map<String, Object>> users = keycloakRestClient.get()
                    .uri("/admin/realms/{realm}/users?username={username}",
                            keycloakConfig.getRealm(), username)
                    .header("Authorization", "Bearer " + adminToken)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});

            if (users == null || users.isEmpty()) {
                log.error("Usuario no encontrado en Keycloak: {}", username);
                throw new RuntimeException("Usuario no encontrado: " + username);
            }

            String userId = (String) users.get(0).get("id");
            if (userId == null) {
                log.error("No se pudo extraer el ID del usuario {}", username);
                throw new RuntimeException("No se pudo obtener el ID del usuario");
            }

            log.debug("Usuario encontrado con ID: {}", userId);
            log.debug("Buscando rol {} en Keycloak", roleName);

            Map<String, Object> role = keycloakRestClient.get()
                    .uri("/admin/realms/{realm}/roles/{roleName}",
                            keycloakConfig.getRealm(), roleName)
                    .header("Authorization", "Bearer " + adminToken)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            if (role == null) {
                log.error("Rol no encontrado en Keycloak: {}", roleName);
                throw new RuntimeException("Rol no encontrado: " + roleName);
            }

            log.debug("Rol encontrado: {}", role.get("name"));
            log.debug("Asignando rol {} al usuario con ID {}", roleName, userId);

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
        log.debug("Validando RegisterUserRequest");

        if (request == null) {
            log.error("RegisterUserRequest es null");
            throw new IllegalArgumentException("Request no puede ser null");
        }
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            log.error("Username vacío en RegisterUserRequest");
            throw new IllegalArgumentException("Username es requerido");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            log.error("Password vacío en RegisterUserRequest para username: {}", request.getUsername());
            throw new IllegalArgumentException("Password es requerido");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            log.error("Email vacío en RegisterUserRequest para username: {}", request.getUsername());
            throw new IllegalArgumentException("Email es requerido");
        }
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            log.error("Nombre vacío en RegisterUserRequest para username: {}", request.getUsername());
            throw new IllegalArgumentException("Nombre es requerido");
        }
        if (request.getApellido() == null || request.getApellido().isBlank()) {
            log.error("Apellido vacío en RegisterUserRequest para username: {}", request.getUsername());
            throw new IllegalArgumentException("Apellido es requerido");
        }

        log.debug("RegisterUserRequest validado exitosamente para username: {}", request.getUsername());
    }

    private String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    public String extractToken(String bearerToken) {
        log.debug("Extrayendo token del header Bearer");

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            String token = bearerToken.substring(7);
            log.debug("Token extraído exitosamente");
            return token;
        }

        log.warn("Bearer token no tiene el formato correcto o es null");
        return null;
    }

    public Map<String, Boolean> validateKeycloakId(String keycloakId) {
        log.debug("Validando Keycloak ID: {}", keycloakId);

        if (keycloakId == null || keycloakId.isBlank()) {
            log.warn("Keycloak ID vacío o null en validación");
            return Map.of("exists", false);
        }

        try {
            Map<String, Object> user = keycloakRestClient.get()
                    .uri("/admin/realms/{realm}/users/{userId}",
                            keycloakConfig.getRealm(), keycloakId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<Map<String, Object>>() {});

            boolean exists = user != null && user.get("id") != null;

            if (exists) {
                log.info("Keycloak ID {} validado exitosamente - usuario existe", keycloakId);
            } else {
                log.warn("Keycloak ID {} no existe o respuesta inválida", keycloakId);
            }

            return Map.of("exists", exists);

        } catch (RestClientException e) {
            log.error("Error al validar Keycloak ID {}: {}", keycloakId, e.getMessage(), e);
            return Map.of("exists", false);
        }
    }
}
