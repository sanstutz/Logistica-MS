package back.tarifas.mstarifas.DTOs;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class TarifaContenedorDTO {
    private UUID id;
    private String descripcion;
    private Double rangoVolumenMin;
    private Double rangoVolumenMax;
    private Double rangoPesoMin;
    private Double rangoPesoMax;
    private BigDecimal costoKmBase;
    private LocalDate vigenteDesde;
    private LocalDate vigenteHasta;
}