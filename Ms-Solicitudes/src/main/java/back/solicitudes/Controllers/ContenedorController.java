package back.solicitudes.Controllers;

import back.solicitudes.DTOs.contenedor.*;
import back.solicitudes.Services.ContenedorService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/contenedores")
public class ContenedorController {

    private static final Logger log = LoggerFactory.getLogger(ContenedorController.class);

    @Autowired
    private ContenedorService contenedorService;

    @GetMapping
    public ResponseEntity<List<ContenedorDTO>> findAll() {
        log.info("GET /api/contenedores - Obteniendo todos los contenedores");
        List<ContenedorDTO> contenedores = contenedorService.findAllDTO();
        log.debug("Retornando {} contenedores", contenedores.size());
        return ResponseEntity.ok(contenedores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContenedorDetalleDTO> findById(@PathVariable UUID id) {
        log.info("GET /api/contenedores/{} - Obteniendo contenedor por ID", id);
        ContenedorDetalleDTO dto = contenedorService.findByIdDTO(id);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContenedorDTO> update(@PathVariable UUID id,
                                                       @Valid @RequestBody ContenedorActualizacionDTO dto) {
        log.info("PUT /api/contenedores/{} - Actualizando contenedor", id);
        ContenedorDTO actualizado = contenedorService.update(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ContenedorDTO> partialUpdate(@PathVariable UUID id,
                                                              @Valid @RequestBody ContenedorActualizacionParcialDTO dto) {
        log.info("PATCH /api/contenedores/{} - Actualizando parcialmente contenedor", id);
        ContenedorDTO actualizado = contenedorService.partialUpdate(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@PathVariable UUID id) {
        log.info("DELETE /api/contenedores/{} - Eliminando contenedor", id);
        contenedorService.delete(id);
        log.info("Contenedor eliminado exitosamente");
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<ContenedorDTO>> getContenedoresPendientesBySolicitudId(
            @RequestParam(required = false, name = "estado") String estado
    ){
        log.info("GET /api/contenedores/pendientes?estado={} - Obteniendo contenedores pendientes", estado);
        List<ContenedorDTO> contenedores = contenedorService.getContenedoresPendientes(estado);
        log.debug("Retornando {} contenedores pendientes", contenedores.size());
        return ResponseEntity.ok(contenedores);
    }

}
