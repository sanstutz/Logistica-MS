package back.rutas.DTOs;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public class TramoPostDTO {
    public Integer orden;
    public Integer tipoId;
    public Double latitudOrigen;
    public Double longitudOrigen;
    public Double latitudDestino;
    public Double longitudDestino;
    public String descripcionOrigen;
    public String descripcionDestino;
    public String depositoOrigenId;
    public String depositoDestinoId;
}
