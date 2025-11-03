package back.rutas.Mappers;

import java.util.List;

import back.rutas.DTOs.TramoGetDTO;
import back.rutas.Models.Tramo;

public class TramoMapper {
    public static TramoGetDTO mapToTramoGetDTO(Tramo tramo) {
        return new TramoGetDTO(
            tramo.getId(),
            tramo.getOrden(),
            tramo.getTipo(),
            tramo.getEstado(),
            tramo.getLatitudOrigen(),
            tramo.getLongitudOrigen(),
            tramo.getLatitudDestino(),
            tramo.getLongitudDestino(),
            tramo.getDescripcionOrigen(),
            tramo.getDescripcionDestino(),
            tramo.getTiempoEstimado(),
            tramo.getTiempoReal(),
            tramo.getCostoAproximado(),
            tramo.getCostoReal(),
            tramo.getFechaEstimadaInicio(),
            tramo.getFechaEstimadaFin(),
            tramo.getFechaRealInicio(),
            tramo.getFechaRealFin(),
            tramo.getCamionId(),
            tramo.getDepositoOrigenId(),
            tramo.getDepositoDestinoId()
        );
    }

    public static List<TramoGetDTO> mapToTramoGetDTOs(List<Tramo> tramos) {
        return tramos.stream()
                     .map(TramoMapper::mapToTramoGetDTO)
                     .toList();
    }
}
