package back.flota.msflota.DTOs.Tramos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TramoDTO {
    private UUID id;
    private Integer orden;  // era Double, debe ser Integer
    private String tipo;
    private String estado;
    private Double latitudOrigen;
    private Double longitudOrigen;
    private Double latitudDestino;
    private Double longitudDestino;
    private String descripcionOrigen;
    private String descripcionDestino;
    private Integer tiempoEstimado;
    private Integer tiempoReal;
    private Double costoAproximado;
    private Double costoReal;
    private LocalDateTime fechaEstimadaInicio;  // era LocalDate, debe ser LocalDateTime
    private LocalDateTime fechaEstimadaFin;
    private LocalDateTime fechaRealInicio;
    private LocalDateTime fechaRealFin;
    private UUID camionId;
    private UUID depositoOrigenId;
    private UUID depositoDestinoId;
}
