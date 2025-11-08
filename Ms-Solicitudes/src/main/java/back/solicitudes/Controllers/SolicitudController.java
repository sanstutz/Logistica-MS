package back.solicitudes.Controllers;

import back.solicitudes.DTOs.contenedor.ContenedorDetalleDTO;
import back.solicitudes.DTOs.solicitud.*;
import back.solicitudes.Models.EstadoSolicitudHistorial;
import back.solicitudes.Models.Solicitud;
import back.solicitudes.Services.SolicitudService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {
    @Autowired
    private SolicitudService solicitudService;

    @GetMapping
    public List<SolicitudDTO> getSolicitudes(){
        return solicitudService.findAll();
    }

    @GetMapping("/{id}")
    public SolicitudDetalleDTO getSolicitudById(@PathVariable UUID id){
        return solicitudService.findById(id);
    }


    @GetMapping("/{id}/seguimiento")
    public String[] getSeguimientoBySolicitudId(@PathVariable UUID id){
        return solicitudService.getSeguimientoBySolicitudId(id);
    }

    @GetMapping("/{id}/contenedores")
    public ContenedorDetalleDTO getContenedoresBySolicitudId(@PathVariable UUID id){
        return solicitudService.getContenedoresBySolicitudId(id);
    }

    @GetMapping("/{id}/rutas")
    public Map<String, Object> getRutasBySolicitudId(@PathVariable UUID id){
        return solicitudService.getRutasBySolicitudId(id);
    }

    @GetMapping("/{id}/rutas-tentativas")
    public Map<String, Object> getRutasTentativasBySolicitudId(@PathVariable UUID id){
        return solicitudService.getRutasTentativasBySolicitudId(id);
    }

    @GetMapping("/{id}/historial")
    public List<EstadoSolicitudHistorial> getHistorialBySolicitudId(@PathVariable UUID id){
        return solicitudService.getHistorialBySolicitudId(id);
    }

    @PostMapping
    public SolicitudDTO create(
            @Valid @RequestBody SolicitudCreacionDTO solicitud){
        return solicitudService.createSolicitud(solicitud);
    }

    @PutMapping("/{id}")
    public SolicitudDTO update(@PathVariable UUID id,
                            @Valid @RequestBody SolicitudActualizacionDTO solicitudDetails) {
        return solicitudService.update(id, solicitudDetails);
    }

    @PatchMapping("/{id}")
    public SolicitudDTO partialUpdate(@PathVariable UUID id,
                                   @Valid @RequestBody SolicitudActualizacionParcialDTO solicitudDetails) {
        return solicitudService.partialUpdate(id, solicitudDetails);
    }

    @PatchMapping("/{id}/estado")
    public Solicitud updateEstado(@PathVariable UUID id, @RequestBody String estadoUpdate) {
        return solicitudService.updateState(id, estadoUpdate);
    }

    @PatchMapping("/{id}/ruta")
    public Solicitud updateRuta(@PathVariable UUID id, @RequestBody UUID rutaUpdate) {
        return solicitudService.updateRuta(id, rutaUpdate);
    }

    @PatchMapping("/{id}/costos-finales")
    public Solicitud updateCostosFinales(@PathVariable UUID id, @RequestBody Map<String, Object> costosFinalesUpdate) {
        return solicitudService.updateCostosFinales(id, costosFinalesUpdate);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        solicitudService.deleteById(id);
    }


}
