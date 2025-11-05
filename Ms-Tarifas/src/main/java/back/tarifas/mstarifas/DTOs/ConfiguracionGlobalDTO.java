package back.tarifas.mstarifas.DTOs;

import lombok.Data;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class ConfiguracionGlobalDTO {
    private UUID id;
    private String clave;
    private Double valor;
    private String unidad;
    private String descripcion;
    private LocalDate vigenteDesde;
    private LocalDate vigenteHasta;
}