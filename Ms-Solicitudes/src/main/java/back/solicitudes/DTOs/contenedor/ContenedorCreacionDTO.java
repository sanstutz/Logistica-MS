package back.solicitudes.DTOs.contenedor;

import back.solicitudes.Models.Solicitud;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorCreacionDTO {

    private Solicitud solicitud;
    private Double peso;
    private Double volumen;
}