package back.depositos.msdepositos.Exceptions;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Estructura de respuesta para errores")
public class ErrorResponse {

    @Schema(description = "Código de estado HTTP", example = "404")
    private int status;

    @Schema(description = "Mensaje de error", example = "Depósito no encontrado con id: 1")
    private String message;

    @Schema(description = "Descripción detallada del error", example = "El depósito solicitado no existe en la base de datos")
    private String details;

    @Schema(description = "Timestamp del error", example = "2025-11-08T20:30:14")
    private LocalDateTime timestamp;

    @Schema(description = "Ruta de la petición", example = "/api/depositos/1")
    private String path;

    public ErrorResponse(int status, String message, String details, String path) {
        this.status = status;
        this.message = message;
        this.details = details;
        this.timestamp = LocalDateTime.now();
        this.path = path;
    }
}
