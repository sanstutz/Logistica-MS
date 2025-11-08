package back.solicitudes.DTOs.contenedor;

import back.solicitudes.Models.Cliente;
import back.solicitudes.Models.EstadoContenedorEnum;
import back.solicitudes.Models.Solicitud;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorCreacionDTO {

    private Solicitud solicitud;
    private Double peso;
    private Double volumen;
}