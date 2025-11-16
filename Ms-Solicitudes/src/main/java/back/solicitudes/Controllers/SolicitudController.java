package back.solicitudes.Controllers;

import back.solicitudes.DTOs.contenedor.ContenedorDTO;
import back.solicitudes.DTOs.rutas.RutaDetalleDTO;
import back.solicitudes.DTOs.rutas.RutaGetDTO;
import back.solicitudes.DTOs.rutas.RutaTentativaDTO;
import back.solicitudes.DTOs.solicitud.*;
import back.solicitudes.Services.SolicitudService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<List<SolicitudDTO>> getSolicitudes(){

        return ResponseEntity.ok(solicitudService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SolicitudDetalleDTO> getSolicitudById(@PathVariable UUID id){
        return ResponseEntity.ok(solicitudService.findById(id));
    }


    @GetMapping("/{id}/seguimiento")
    public ResponseEntity<SeguimientoDTO> getSeguimientoBySolicitudId(@PathVariable UUID id){
        return ResponseEntity.ok(solicitudService.getSeguimientoBySolicitudId(id));
    }


    @GetMapping("/{id}/contenedor")
    public ResponseEntity<ContenedorDTO> getContenedoresBySolicitudId(@PathVariable UUID id){
        return ResponseEntity.ok(solicitudService.getContenedoresBySolicitudId(id));
    }

    @GetMapping("/{id}/rutas")
    public ResponseEntity<RutaDetalleDTO> getRutasBySolicitudId(@PathVariable UUID id){
        return ResponseEntity.ok(solicitudService.getRutasBySolicitudId(id));
    }

    @GetMapping("/{id}/rutas-tentativas")
    public ResponseEntity<List<RutaTentativaDTO>> getRutasTentativasBySolicitudId(
            @PathVariable UUID id
    ){
        return ResponseEntity.ok(solicitudService.getRutasTentativasBySolicitudId(id));
    }

    @GetMapping("/{id}/historial")
    public ResponseEntity<List<EstadoSolicitudHistorialDTO>> getHistorialBySolicitudId(@PathVariable UUID id){
        return ResponseEntity.ok(solicitudService.getHistorialBySolicitudId(id));
    }

    @PostMapping
    public ResponseEntity<SolicitudDTO> create(
            @Valid @RequestBody SolicitudCreacionDTO solicitud){
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(solicitudService.createSolicitud(solicitud));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SolicitudDTO> update(@PathVariable UUID id,
                            @Valid @RequestBody SolicitudActualizacionDTO solicitudDetails) {
        return ResponseEntity.ok(solicitudService.update(id, solicitudDetails));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SolicitudDTO> partialUpdate(@PathVariable UUID id,
                                   @Valid @RequestBody SolicitudActualizacionParcialDTO solicitudDetails) {
        return ResponseEntity.ok(solicitudService.partialUpdate(id, solicitudDetails));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<SolicitudDTO> updateEstado(@PathVariable UUID id, @RequestBody String estadoUpdate) {
        return ResponseEntity.ok(solicitudService.updateState(id, estadoUpdate));
    }

    @PatchMapping("/{id}/ruta")
    public ResponseEntity<SolicitudDTO> updateRuta(@PathVariable UUID id, @RequestBody UUID rutaUpdate) {
        return ResponseEntity.ok(solicitudService.updateRuta(id, rutaUpdate));
    }

    @PatchMapping("/{id}/costos-finales")
    public ResponseEntity<SolicitudDTO> updateCostosFinales(@PathVariable UUID id, @RequestBody Map<String, Object> costosFinalesUpdate) {
        return ResponseEntity.ok(solicitudService.updateCostosFinales(id, costosFinalesUpdate));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@PathVariable UUID id) {
        solicitudService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/ruta-iniciada")
    public ResponseEntity<SolicitudDTO> marcarRutaIniciada(@PathVariable UUID id) {
        return ResponseEntity.ok(solicitudService.iniciarSolicitud(id));
    }

    @PatchMapping("/{id}/ruta-finalizada")
    public ResponseEntity<SolicitudDTO> marcarRutaFinalizada(@PathVariable UUID id,
                                                            @RequestBody RutaGetDTO rutaDto) {
        return ResponseEntity.ok(solicitudService.finalizarSolicitud(id, rutaDto));
    }
}
