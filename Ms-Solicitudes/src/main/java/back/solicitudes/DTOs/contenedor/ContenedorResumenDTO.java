package back.solicitudes.DTOs.contenedor;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContenedorResumenDTO {

    private UUID id;
    private String identificadorUnico;

    // Estado legible del contenedor (sin incluir toda la entidad)
    private String estadoNombre;

    private Double peso;
    private Double volumen;
}
