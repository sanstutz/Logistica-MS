package back.depositos.msdepositos.DTOs.request;

import java.math.BigDecimal;
import java.util.UUID;

import back.depositos.msdepositos.Models.EstadoDeposito;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para crear o actualizar un Depósito
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO para crear o actualizar un depósito")
public class DepositoRequestDTO {

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombre del depósito", example = "Depósito Central")
    private String nombre;

    @NotBlank(message = "La dirección es obligatoria")
    @Schema(description = "Dirección del depósito", example = "Av. Libertador 1234")
    private String direccion;

    @NotNull(message = "La latitud es obligatoria")
    @Schema(description = "Latitud del depósito", example = "-34.6037")
    private Double latitud;
    
    @NotNull(message = "La longitud es obligatoria")
    @Schema(description = "Longitud del depósito", example = "-58.3816")
    private Double longitud;

    @NotNull(message = "El ID de la ciudad es obligatorio")
    @Schema(description = "ID de la ciudad donde se ubica el depósito", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID ciudadId;

    @Schema(description = "Capacidad en metros cúbicos", example = "1000.0")
    private Double capacidad;

    @Schema(description = "Costo de estadía diaria", example = "1500.50")
    private BigDecimal costoEstadiaDiaria;

    @Schema(description = "Observaciones adicionales", example = "Depósito con acceso restringido")
    private String observaciones;
}
