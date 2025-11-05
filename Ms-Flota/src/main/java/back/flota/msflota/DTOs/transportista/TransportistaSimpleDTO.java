package back.flota.msflota.DTOs.transportista;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransportistaSimpleDTO {
    
    private UUID id;
    private UUID keycloakId;
    private String nombre;
    private String apellido;
    private String dni;
    private String telefono;
    private String email;
}

