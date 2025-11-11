package back.rutas.DTOs.Tramo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TramoTentativoGetDTO {

    private String origenDescripcion;

    private String destinoDescripcion;

    private double latitudOrigen;

    private double longitudOrigen;

    private double latitudDestino;

    private double longitudDestino;

    private String tipoTramo;

    private String estadoTramo;

    private double distanciaEstimada;

    private int duracionEstimada;
}