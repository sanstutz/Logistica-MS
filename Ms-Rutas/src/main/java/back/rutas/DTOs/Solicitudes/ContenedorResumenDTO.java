package back.rutas.DTOs.Solicitudes;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ContenedorResumenDTO {
    private UUID id;
    private UUID identificadorUnico;

    private Double peso;
    private Double volumen;
}
