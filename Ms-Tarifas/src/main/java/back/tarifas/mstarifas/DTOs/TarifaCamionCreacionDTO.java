package back.tarifas.mstarifas.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class TarifaCamionCreacionDTO {

    @NotNull(message = "El camionId es obligatorio")
    private UUID camionId;

    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;

    @NotNull(message = "El costo base por km es obligatorio")
    @PositiveOrZero(message = "El costo no puede ser negativo")
    private BigDecimal costoBaseKm;

    private Double multiplicadorCapacidad;

    @NotNull(message = "La fecha de inicio de vigencia es obligatoria")
    private LocalDate fechaVigenciaDesde;

    private LocalDate fechaVigenciaHasta;
}