package back.solicitudes.Controllers;

import back.solicitudes.DTOs.contenedor.ContenedorDTO;
import back.solicitudes.DTOs.rutas.RutaDetalleDTO;
import back.solicitudes.DTOs.rutas.RutaGetDTO;
import back.solicitudes.DTOs.rutas.RutaTentativaDTO;
import back.solicitudes.DTOs.solicitud.*;
import back.solicitudes.Services.SolicitudService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/solicitudes")
public class SolicitudController {

    private static final Logger log = LoggerFactory.getLogger(SolicitudController.class);

    @Autowired
    private SolicitudService solicitudService;

    @GetMapping
    public ResponseEntity<List<SolicitudDTO>> getSolicitudes(){
        log.info("GET /api/solicitudes - Obteniendo todas las solicitudes");
        List<SolicitudDTO> solicitudes = solicitudService.findAll();
        log.debug("Retornando {} solicitudes", solicitudes.size());
        return ResponseEntity.ok(solicitudes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudDetalleDTO> getSolicitudById(@PathVariable UUID id){
        log.info("GET /api/solicitudes/{} - Obteniendo solicitud por ID", id);
        SolicitudDetalleDTO solicitud = solicitudService.findById(id);
        return ResponseEntity.ok(solicitud);
    }


    @GetMapping("/{id}/seguimiento")
    public ResponseEntity<SeguimientoDTO> getSeguimientoBySolicitudId(@PathVariable UUID id){
        log.info("GET /api/solicitudes/{}/seguimiento - Obteniendo seguimiento de solicitud", id);
        SeguimientoDTO seguimiento = solicitudService.getSeguimientoBySolicitudId(id);
        return ResponseEntity.ok(seguimiento);
    }


    @GetMapping("/{id}/contenedor")
    public ResponseEntity<ContenedorDTO> getContenedoresBySolicitudId(@PathVariable UUID id){
        log.info("GET /api/solicitudes/{}/contenedor - Obteniendo contenedor de solicitud", id);
        ContenedorDTO contenedor = solicitudService.getContenedoresBySolicitudId(id);
        return ResponseEntity.ok(contenedor);
    }

    @GetMapping("/{id}/rutas")
    public ResponseEntity<RutaDetalleDTO> getRutasBySolicitudId(@PathVariable UUID id){
        log.info("GET /api/solicitudes/{}/rutas - Obteniendo ruta de solicitud", id);
        RutaDetalleDTO ruta = solicitudService.getRutasBySolicitudId(id);
        return ResponseEntity.ok(ruta);
    }

    @GetMapping("/{id}/rutas-tentativas")
    public ResponseEntity<List<RutaTentativaDTO>> getRutasTentativasBySolicitudId(
            @PathVariable UUID id
    ){
        log.info("GET /api/solicitudes/{}/rutas-tentativas - Obteniendo rutas tentativas", id);
        List<RutaTentativaDTO> rutas = solicitudService.getRutasTentativasBySolicitudId(id);
        log.debug("Retornando {} rutas tentativas", rutas.size());
        return ResponseEntity.ok(rutas);
    }

    @GetMapping("/{id}/historial")
    public ResponseEntity<List<EstadoSolicitudHistorialDTO>> getHistorialBySolicitudId(@PathVariable UUID id){
        log.info("GET /api/solicitudes/{}/historial - Obteniendo historial de estados", id);
        List<EstadoSolicitudHistorialDTO> historial = solicitudService.getHistorialBySolicitudId(id);
        return ResponseEntity.ok(historial);
    }
    // Comento
    @PostMapping
    public ResponseEntity<SolicitudDTO> create(
            @Valid @RequestBody SolicitudCreacionDTO solicitud){
        log.info("POST /api/solicitudes - Creando nueva solicitud");
        SolicitudDTO creada = solicitudService.createSolicitud(solicitud);
        log.info("Solicitud creada con ID: {}", creada.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SolicitudDTO> update(@PathVariable UUID id,
                            @Valid @RequestBody SolicitudActualizacionDTO solicitudDetails) {
        log.info("PUT /api/solicitudes/{} - Actualizando solicitud", id);
        SolicitudDTO actualizada = solicitudService.update(id, solicitudDetails);
        return ResponseEntity.ok(actualizada);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SolicitudDTO> partialUpdate(@PathVariable UUID id,
                                   @Valid @RequestBody SolicitudActualizacionParcialDTO solicitudDetails) {
        log.info("PATCH /api/solicitudes/{} - Actualizando parcialmente solicitud", id);
        SolicitudDTO actualizada = solicitudService.partialUpdate(id, solicitudDetails);
        return ResponseEntity.ok(actualizada);
    }

    @PatchMapping("/{id}/ruta")
    public ResponseEntity<SolicitudDTO> updateRuta(@PathVariable UUID id, @RequestBody UUID rutaUpdate) {
        log.info("PATCH /api/solicitudes/{}/ruta - Asignando ruta a solicitud", id);
        SolicitudDTO actualizada = solicitudService.updateRuta(id, rutaUpdate);
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@PathVariable UUID id) {
        log.info("DELETE /api/solicitudes/{} - Eliminando solicitud", id);
        solicitudService.deleteById(id);
        log.info("Solicitud eliminada exitosamente");
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/ruta-iniciada")
    public ResponseEntity<SolicitudDTO> marcarRutaIniciada(@PathVariable UUID id) {
        log.info("PATCH /api/solicitudes/{}/ruta-iniciada - Marcando ruta como iniciada", id);
        SolicitudDTO actualizada = solicitudService.iniciarSolicitud(id);
        return ResponseEntity.ok(actualizada);
    }

    @PatchMapping("/{id}/ruta-finalizada")
    public ResponseEntity<SolicitudDTO> marcarRutaFinalizada(@PathVariable UUID id,
                                                            @RequestBody RutaGetDTO rutaDto) {
        log.info("PATCH /api/solicitudes/{}/ruta-finalizada - Marcando ruta como finalizada", id);
        SolicitudDTO actualizada = solicitudService.finalizarSolicitud(id, rutaDto);
        return ResponseEntity.ok(actualizada);
    }
}
