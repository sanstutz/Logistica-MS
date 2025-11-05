package back.tarifas.mstarifas.DTOs;

import lombok.Data;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class TarifaCamionDTO {
    private UUID id;
    private UUID camionId;
    private String descripcion;
    private Double costoBaseKm;
    private Double multiplicadorCapacidad;
    private LocalDate fechaVigenciaDesde;
    private LocalDate fechaVigenciaHasta;
}