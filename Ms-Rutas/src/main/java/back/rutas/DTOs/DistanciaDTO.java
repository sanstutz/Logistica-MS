package back.rutas.DTOs;

import lombok.Data;

@Data
public class DistanciaDTO {
    private String origen;
    private String destino;
    private double kilometros;
    private int duracion;
    private String duracionTexto;
}
