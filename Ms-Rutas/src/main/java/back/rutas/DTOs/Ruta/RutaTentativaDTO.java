package back.rutas.DTOs.Ruta;

import back.rutas.DTOs.Tramo.TramoTentativoGetDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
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