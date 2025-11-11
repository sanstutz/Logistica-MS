package back.rutas.DTOs.Tramo;

import back.rutas.Models.EstadoRuta;
import back.rutas.Models.EstadoTramo;
import back.rutas.Models.TipoTramo;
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

    private TipoTramo tipoTramo;

    private EstadoTramo estadoTramo;

    private double distanciaEstimada;

    private int duracionEstimada;
}