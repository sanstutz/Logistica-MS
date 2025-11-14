package back.rutas.DTOs.Tramo;

import back.rutas.Models.Ruta;
import back.rutas.Models.TipoTramo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TramoPostDTO {
    private Ruta ruta;
    private Integer orden;
    private TipoTramo tipo;
    private Double latitudOrigen;
    private Double longitudOrigen;
    private Double latitudDestino;
    private Double longitudDestino;
    private String descripcionOrigen;
    private String descripcionDestino;
    private UUID depositoOrigenId;
    private UUID depositoDestinoId;
}

