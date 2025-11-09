package back.solicitudes.DTOs.cliente;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteDTO {
    private UUID id;
    private UUID keycloakId;
    private String nombre;
    private String apellido;
    private String razonSocial;
    private String email;
    private String telefono;
}


