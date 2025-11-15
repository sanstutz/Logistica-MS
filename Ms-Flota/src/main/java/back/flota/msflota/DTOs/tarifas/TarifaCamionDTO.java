package back.flota.msflota.DTOs.tarifas;

import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TarifaCamionDTO {

    private UUID camionId;

    private String descripcion;

    private double costoBaseKm;

    private LocalDate fechaVigenciaDesde;

    private LocalDate fechaVigenciaHasta;
}