package back.rutas.DTOs;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import back.rutas.Models.EstadoRuta;
import back.rutas.Models.Tramo;
import lombok.AllArgsConstructor;

@AllArgsConstructor
// para el GET por id, incluye tramos SIN la ruta
public class RutaDetalleGetDTO {
    public UUID id;
    public UUID solicitudId;
    public EstadoRuta estadoId;
    public String direccionOrigen;
    public Double latitudOrigen;
    public Double longitudOrigen;
    public String direccionDestino;
    public Double latitudDestino;
    public Double longitudDestino;
    public Integer tiempoEstimado;
    public BigDecimal costoEstimado;
    public Integer tiempoReal;
    public BigDecimal costoReal;
    public List<Tramo> tramos;
}

