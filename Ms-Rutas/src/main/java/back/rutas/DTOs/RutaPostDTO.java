package back.rutas.DTOs;

import lombok.AllArgsConstructor;

@AllArgsConstructor
// para los POST/PATCH
public class RutaPostDTO {
    public String solicitudId; // UUID se parsea a String en JSON
    // public int estadoId; // el estado inicial es estimado, lo asigna el service
    public String direccionOrigen;
    public String direccionDestino;
    public Double latitudOrigen;
    public Double longitudOrigen;
    public Double latitudDestino;
    public Double longitudDestino;
}
