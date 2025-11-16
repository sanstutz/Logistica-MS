package back.rutas.DTOs.Contenedores;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ContenedorEnDepositoDTO {
    private UUID contenedorId;
    private UUID tramoOrigenId;
    private UUID tramoDestinoId;
}
