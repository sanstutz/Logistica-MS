package back.solicitudes.DTOs.solicitud;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstadoSolicitudHistorialDTO {

    private UUID id;
    private UUID solicitudId; // Aplanamos la solicitud
    private String estadoNombre; // Aplanamos el estado
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin; // Puede ser null si es el estado actual
}