package back.tarifas.mstarifas.DTOs;

import lombok.Data;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class TarifaDepositoDTO {
    private UUID id;
    private UUID depositoId;
    private Double costoEstadiaDiaria;
    private LocalDate fechaVigenciaDesde;
    private LocalDate fechaVigenciaHasta;
}