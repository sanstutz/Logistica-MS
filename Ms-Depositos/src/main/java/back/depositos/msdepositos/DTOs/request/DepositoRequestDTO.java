package back.depositos.msdepositos.DTOs.request;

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

    @Schema(description = "Ciudad donde se ubica el depósito", example = "Buenos Aires")
    private String ciudad;

    @Schema(description = "Provincia donde se ubica el depósito", example = "Buenos Aires")
    private String provincia;

    @Schema(description = "Código postal", example = "1425")
    private String codigoPostal;

    @Schema(description = "Capacidad en metros cúbicos", example = "1000.0")
    private Double capacidad;

    @NotNull(message = "El estado activo es obligatorio")
    @Schema(description = "Indica si el depósito está activo", example = "true")
    private Boolean activo;
}
