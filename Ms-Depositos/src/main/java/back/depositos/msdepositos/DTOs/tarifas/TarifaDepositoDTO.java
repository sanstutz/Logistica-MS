package back.depositos.msdepositos.DTOs.tarifas;

import java.time.LocalDate;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TarifaDepositoDTO {
    private UUID depositoId;

    private double costoEstadiaDiaria;

    private LocalDate fechaVigenciaDesde;

    private LocalDate fechaVigenciaHasta;
}
