package back.solicitudes.DTOs.contenedor;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorLocalizacionDTO {

    private UUID id;
    private UUID contenedorId; // Aplanamos la relación
    private String tipo;
    private UUID referenciaId;
    private String descripcion;
    private Double lat;
    private Double lng;
    private LocalDateTime fechaRegistro;
}