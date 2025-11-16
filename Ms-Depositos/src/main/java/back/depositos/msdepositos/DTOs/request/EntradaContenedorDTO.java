package back.depositos.msdepositos.DTOs.request;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntradaContenedorDTO {
    private UUID contenedorId;
    private UUID tramoOrigenId;
    private UUID tramoDestinoId;

}