package back.rutas.DTOs.Solicitudes;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
// solo quiero ver que exista
public class SolicitudGetDTO {
    private UUID id;
    private ContenedorResumenDTO contenedor;
}
