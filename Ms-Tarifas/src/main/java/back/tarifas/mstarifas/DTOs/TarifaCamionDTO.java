package back.tarifas.mstarifas.DTOs;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class TarifaCamionDTO {
    private UUID id;
    private UUID camionId;
    private String descripcion;
    private BigDecimal costoBaseKm;
    private Double multiplicadorCapacidad;
    private LocalDate fechaVigenciaDesde;
    private LocalDate fechaVigenciaHasta;
}