package back.solicitudes.DTOs.rutas;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class RutaTentativaDTO {
    private UUID id;

    private UUID solicitudId;

    private int cantidadTramos;

    private int cantidadDepositos;

    private double distanciaTotalKm;

    private int duracionEstimadaTotal;

    private double costoEstimadoTotal;

    private List<TramoTentativoGetDTO> tramos;
}
