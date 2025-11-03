package back.rutas.DTOs;

import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;

import back.rutas.Models.EstadoTramo;
import back.rutas.Models.TipoTramo;
import lombok.AllArgsConstructor;

@AllArgsConstructor
// Usado con los GET de las rutas
// NO AGREGAR LA RUTA, causa un ciclo recursivo.
public class TramoGetDTO {
    public UUID id;
    public int orden;
    public TipoTramo tipo;
    public EstadoTramo estado;
    public double latitudOrigen;
    public double longitudOrigen;
    public double latitudDestino;
    public double longitudDestino;
    public String descripcionOrigen;
    public String descripcionDestino;
    public int tiempoEstimado;
    public int tiempoReal;
    public BigDecimal costoAproximado;
    public BigDecimal costoReal;
    public Date fechaEstimadaInicio;
    public Date fechaEstimadaFin;
    public Date fechaRealInicio;
    public Date fechaRealFin;
    public UUID camionId;
    public UUID depositoOrigenId;
    public UUID depositoDestinoId;
}
