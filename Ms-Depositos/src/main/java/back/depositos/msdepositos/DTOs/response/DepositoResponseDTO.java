package back.depositos.msdepositos.DTOs.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para devolver información de un Depósito
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepositoResponseDTO {

    private Long id;
    private String nombre;
}
