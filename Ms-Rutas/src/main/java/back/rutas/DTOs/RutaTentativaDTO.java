package back.rutas.DTOs;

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

    private UUID solicitudId;

    private int cantidadTramos;

    private int cantidadDepositos;

    /** Distancia total en kilómetros de la ruta */
    private double distanciaTotalKm;

    /** Duración total estimada en minutos */
    private int duracionTotalMin;

    /** Costo estimado total de la ruta (opcional según lógica de negocio) */
    private double costoEstimadoTotal;

    /** Lista de tramos que componen esta ruta tentativa */
    private List<TramoTentativoGetDTO> tramos;
}