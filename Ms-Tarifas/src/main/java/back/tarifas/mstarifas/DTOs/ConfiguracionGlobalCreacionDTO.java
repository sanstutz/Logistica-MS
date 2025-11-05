package back.tarifas.mstarifas.DTOs;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class ConfiguracionGlobalCreacionDTO {

    @NotBlank
    private String clave;

    @NotNull
    private Double valor;

    private String unidad;
    private String descripcion;
    private LocalDate vigenteDesde;
    private LocalDate vigenteHasta;
}