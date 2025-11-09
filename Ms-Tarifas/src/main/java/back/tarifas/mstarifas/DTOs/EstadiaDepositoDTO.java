package back.tarifas.mstarifas.DTOs;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EstadiaDepositoDTO {
    private UUID depositoId;
    private int diasEstadia;
    
}
