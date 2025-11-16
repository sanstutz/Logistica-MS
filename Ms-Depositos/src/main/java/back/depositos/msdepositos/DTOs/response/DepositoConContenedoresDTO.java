package back.depositos.msdepositos.DTOs.response;

import java.util.List;
import java.util.UUID;

import back.depositos.msdepositos.Models.EstadoDeposito;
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
public class DepositoConContenedoresDTO {

    @Schema(description = "ID del depósito", example = "1")
    private UUID id;

    @Schema(description = "Nombre del depósito", example = "Depósito Central")
    private String nombre;

    @Schema(description = "Dirección del depósito", example = "Av. Libertador 1234")
    private String direccion;

    @Schema(description = "Latitud del depósito", example = "-34.6037")
    private Double latitud;

    @Schema(description = "Longitud del depósito", example = "-58.3816")
    private Double longitud;

    @Schema(description = "Ciudad", example = "Buenos Aires")
    private CiudadResponseDTO ciudad;

    @Schema(description = "Capacidad en metros cúbicos", example = "1000.0")
    private Double capacidad;
    
    @Schema(description = "Costo de estadía diaria", example = "1500.50")
    private double costoEstadiaDiaria;

    @Schema(description = "Estado", example = "Activo")
    private EstadoDeposito estado;

    @Schema(description = "Observaciones adicionales", example = "Depósito con acceso restringido")
    private String observaciones;

    @Schema(description = "Contenedores en el depósito")
    private List<ContenedorEnDepositoResponseDTO> contenedoresEnDeposito;
}
