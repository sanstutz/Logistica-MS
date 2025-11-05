package back.tarifas.mstarifas.DTOs;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;
import java.time.LocalDate;

@Data
public class TarifaContenedorCreacionDTO {

    private String descripcion;

    @PositiveOrZero
    private Double rangoVolumenMin;

    @PositiveOrZero
    private Double rangoVolumenMax;

    @PositiveOrZero
    private Double rangoPesoMin;

    @PositiveOrZero
    private Double rangoPesoMax;

    @NotNull
    @PositiveOrZero
    private Double costoKmBase;

    @NotNull
    private LocalDate vigenteDesde;

    private LocalDate vigenteHasta;
}