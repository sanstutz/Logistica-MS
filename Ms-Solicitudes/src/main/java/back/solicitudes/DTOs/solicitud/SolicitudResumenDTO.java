package back.solicitudes.DTOs.solicitud;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class SolicitudResumenDTO {
    private UUID id;
    private String numeroSerial;

    // Para mostrar información básica del estado sin traer la entidad entera
    private String estadoNombre;

    // Origen y destino en texto
    private String origenDireccion;
    private String destinoDireccion;

    // Costos y tiempos básicos
    private Double costoEstimado;
    private Double costoFinal;

    private LocalDateTime fechaSolicitud;
}
