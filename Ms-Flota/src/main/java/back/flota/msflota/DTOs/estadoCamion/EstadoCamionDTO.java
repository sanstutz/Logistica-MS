package back.flota.msflota.DTOs.estadoCamion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EstadoCamionDTO {
    
    private Long id;
    private String nombre;
}
