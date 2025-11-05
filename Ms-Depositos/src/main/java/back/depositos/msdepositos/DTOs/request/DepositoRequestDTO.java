package back.depositos.msdepositos.DTOs.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para crear o actualizar un Depósito
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepositoRequestDTO {

    @NotBlank(message = "El nombre del depósito es obligatorio")
    private String nombre;
}
