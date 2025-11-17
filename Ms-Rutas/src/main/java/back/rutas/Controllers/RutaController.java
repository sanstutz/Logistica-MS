package back.rutas.Controllers;

import back.rutas.DTOs.Ruta.*;
import back.rutas.DTOs.Tramo.TramoGetDTO;
import back.rutas.Services.RutaService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rutas")
public class RutaController {

    private static final Logger log = LoggerFactory.getLogger(RutaController.class);

    @Autowired
    private RutaService rutaService;

    @GetMapping
    public ResponseEntity<List<RutaGetDTO>> findAll() {
        log.info("GET /api/rutas - Obteniendo todas las rutas");
        List<RutaGetDTO> rutas = rutaService.findAll();
        log.info("GET /api/rutas - Se encontraron {} rutas", rutas.size());
        return ResponseEntity.ok(rutas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<RutaDetalleGetDTO> findById(@PathVariable UUID id) {
        log.info("GET /api/rutas/{} - Buscando ruta por ID", id);
        RutaDetalleGetDTO ruta = rutaService.findById(id);
        log.info("GET /api/rutas/{} - Ruta encontrada exitosamente", id);
        return ResponseEntity.ok(ruta);
    }

    @PostMapping
    public ResponseEntity<RutaGetDTO> save(
            @Valid @RequestBody RutaPostDTO data) {
        log.info("POST /api/rutas - Creando nueva ruta para solicitud {}", data.getSolicitudId());
        RutaGetDTO ruta = rutaService.createRuta(data);
        log.info("POST /api/rutas - Ruta creada exitosamente con ID {}", ruta.getId());
        return ResponseEntity.ok(ruta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RutaGetDTO> update(@PathVariable UUID id,
                                    @Valid @RequestBody RutaPostDTO data) {
        log.info("PUT /api/rutas/{} - Actualizando ruta completa", id);
        RutaGetDTO ruta = rutaService.update(id, data);
        log.info("PUT /api/rutas/{} - Ruta actualizada exitosamente", id);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ruta);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<RutaGetDTO> updatePartial(@PathVariable UUID id,
                                                    @Valid @RequestBody RutaPatchDTO data) {
        log.info("PATCH /api/rutas/{} - Actualizando ruta parcialmente", id);
        RutaGetDTO ruta = rutaService.partialUpdate(id, data);
        log.info("PATCH /api/rutas/{} - Ruta actualizada parcialmente exitosamente", id);
        return ResponseEntity.ok(ruta);
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<RutaGetDTO> setEstado(@PathVariable UUID id,
                                       @RequestBody RutaEstadoDTO data) {
        log.info("PATCH /api/rutas/{}/estado - Cambiando estado a {}", id, data.getEstado());
        RutaGetDTO ruta = rutaService.setEstado(id, data);
        log.info("PATCH /api/rutas/{}/estado - Estado actualizado exitosamente", id);
        return ResponseEntity.ok(ruta);
    }

    @PatchMapping("/seleccion/{id}")
    public ResponseEntity<RutaGetDTO> seleccionarRuta(@PathVariable UUID id) {
        log.info("PATCH /api/rutas/seleccion/{} - Seleccionando ruta", id);
        RutaGetDTO ruta = rutaService.seleccionarRuta(id);
        log.info("PATCH /api/rutas/seleccion/{} - Ruta seleccionada exitosamente", id);
        return ResponseEntity.ok(ruta);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<RutaGetDTO> deleteById(@PathVariable UUID id) {
        log.info("DELETE /api/rutas/{} - Eliminando ruta", id);
        rutaService.deleteById(id);
        log.info("DELETE /api/rutas/{} - Ruta eliminada exitosamente", id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/tramos")
    public ResponseEntity<List<TramoGetDTO>> findTramosInRutaById(@PathVariable UUID id) {
        log.info("GET /api/rutas/{}/tramos - Obteniendo tramos de la ruta", id);
        List<TramoGetDTO> tramos = rutaService.findTramosInRutaById(id);
        log.info("GET /api/rutas/{}/tramos - Se encontraron {} tramos", id, tramos.size());
        return ResponseEntity.ok(tramos);
    }

    @PostMapping("/rutas-tentativas")
    public ResponseEntity<List<RutaTentativaDTO>> findRutasTentativas(@Valid @RequestBody PostRutasTentativasDTO data) {
        log.info("POST /api/rutas/rutas-tentativas - Generando rutas tentativas para solicitud {}", data.getSolicitudId());
        List<RutaTentativaDTO> rutas = rutaService.generarRutasTentativas(data);
        log.info("POST /api/rutas/rutas-tentativas - Se generaron {} rutas tentativas", rutas.size());
        return ResponseEntity.ok(rutas);
    }

    // al que no saca esto antes de entregar lo echamos del grupo (yo no cuento)
    @DeleteMapping("/borrar-todas")
    public ResponseEntity<Void> deleteAll() {
        log.warn("DELETE /api/rutas/borrar-todas - Eliminando todas las rutas");
        rutaService.deletAll();
        log.warn("DELETE /api/rutas/borrar-todas - Todas las rutas eliminadas");
        return ResponseEntity.noContent().build();
    }
}
