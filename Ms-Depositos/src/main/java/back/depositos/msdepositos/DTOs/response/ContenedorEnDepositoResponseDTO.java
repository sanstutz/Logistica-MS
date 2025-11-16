package back.depositos.msdepositos.DTOs.response;

import java.time.LocalDateTime;
import java.util.UUID;

import back.depositos.msdepositos.Models.EstadoContenedor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ContenedorEnDepositoResponseDTO {
    private UUID contenedorId;
    private UUID depositoId;
    private UUID tramoOrigenId;
    private UUID tramoDestinoId;
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaSalida;
    private EstadoContenedor estadoActual;
}
