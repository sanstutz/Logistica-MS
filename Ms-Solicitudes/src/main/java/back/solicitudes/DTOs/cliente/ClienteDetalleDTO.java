package back.solicitudes.DTOs.cliente;

import back.solicitudes.DTOs.contenedor.ContenedorResumenDTO;
import back.solicitudes.DTOs.solicitud.SolicitudResumenDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClienteDetalleDTO {
    private UUID id;

    private UUID keycloakId;

    private String nombre;

    private String apellido;

    private String razonSocial;

    private String email;

    private String telefono;

    private List<SolicitudResumenDTO> solicitudes;

    private List<ContenedorResumenDTO> contenedores;
}
