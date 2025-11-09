package back.depositos.msdepositos.DTOs.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para devolver información de un Depósito
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO de respuesta de un depósito")
public class DepositoResponseDTO {

    @Schema(description = "ID del depósito", example = "1")
    private Long id;

    @Schema(description = "Nombre del depósito", example = "Depósito Central")
    private String nombre;

    @Schema(description = "Dirección del depósito", example = "Av. Libertador 1234")
    private String direccion;

    @Schema(description = "Ciudad", example = "Buenos Aires")
    private String ciudad;

    @Schema(description = "Provincia", example = "Buenos Aires")
    private String provincia;

    @Schema(description = "Código postal", example = "1425")
    private String codigoPostal;

    @Schema(description = "Capacidad en metros cúbicos", example = "1000.0")
    private Double capacidad;

    @Schema(description = "Estado activo", example = "true")
    private Boolean activo;
}
