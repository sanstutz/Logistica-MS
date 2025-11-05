package back.rutas.DTOs.Tramo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TramoPostDTO {
    private Integer orden;
    private Integer tipoId;
    private Double latitudOrigen;
    private Double longitudOrigen;
    private Double latitudDestino;
    private Double longitudDestino;
    private String descripcionOrigen;
    private String descripcionDestino;
    private String depositoOrigenId;
    private String depositoDestinoId;
}

