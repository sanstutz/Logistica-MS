package back.flota.msflota.DTOs.transportista;

import back.flota.msflota.DTOs.camion.CamionSimpleDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransportistaDetalleDTO {

    private UUID id;
    private UUID keycloakId;
    private String nombre;
    private String apellido;
    private String dni;
    private String telefono;
    private String email;
    private List<CamionSimpleDTO> camiones;
}

