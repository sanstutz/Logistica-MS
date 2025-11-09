package back.solicitudes.DTOs.contenedor;

import back.solicitudes.Models.Cliente;
import back.solicitudes.Models.EstadoContenedorEnum;
import back.solicitudes.Models.Solicitud;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContenedorDTO {
    private UUID id;
    private UUID identificadorUnico;
    private UUID clienteId;
    private UUID solicitudId;
    private Double peso;
    private Double volumen;
    private EstadoContenedorEnum estado;
}
