package back.gateway.models;

import lombok.Data;

@Data
public class RegisterUserRequest {
    // Datos de autenticación (Keycloak)
    private String username;
    private String password;
    private String email;

    // Datos de negocio (Cliente)
    private String nombre;
    private String apellido;
    private String telefono;
    private String razonSocial;
}