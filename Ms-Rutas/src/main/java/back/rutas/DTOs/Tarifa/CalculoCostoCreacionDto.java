package back.rutas.DTOs.Tarifa;

import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalculoCostoCreacionDto {
    private UUID solicitudId;
    private UUID rutaId;

    private double volumenContenedorM3;
    private double pesoContenedorKg;
    private List<TramoTarifaDto> tramos;
    private String detalle;
}
