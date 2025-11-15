package back.tarifas.mstarifas.DTOs;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class TarifaDepositoCreacionDTO {

    @NotNull
    private UUID depositoId;

    @NotNull
    @PositiveOrZero
    private double costoEstadiaDiaria;

    @NotNull
    private LocalDate fechaVigenciaDesde;

    private LocalDate fechaVigenciaHasta;
}