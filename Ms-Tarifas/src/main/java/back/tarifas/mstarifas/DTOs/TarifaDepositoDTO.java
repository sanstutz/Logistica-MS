package back.tarifas.mstarifas.DTOs;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class TarifaDepositoDTO {
    private UUID id;
    private UUID depositoId;
    private BigDecimal costoEstadiaDiaria;
    private LocalDate fechaVigenciaDesde;
    private LocalDate fechaVigenciaHasta;
}