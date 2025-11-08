package back.solicitudes.DTOs.contenedor;

import back.solicitudes.Models.EstadoContenedorEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ContenedorResumenDTO {

    private UUID id;
    private UUID identificadorUnico;

    private EstadoContenedorEnum estado;

    private Double peso;
    private Double volumen;
}
