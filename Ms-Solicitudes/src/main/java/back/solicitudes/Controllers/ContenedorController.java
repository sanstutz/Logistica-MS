package back.solicitudes.Controllers;

import back.solicitudes.DTOs.contenedor.*;
import back.solicitudes.Services.ContenedorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/contenedores")
public class ContenedorController {

    @Autowired
    private ContenedorService contenedorService;

    @GetMapping
    public ResponseEntity<List<ContenedorDTO>> findAll() {
        return ResponseEntity.ok(contenedorService.findAllDTO());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContenedorDetalleDTO> findById(@PathVariable UUID id) {
        ContenedorDetalleDTO dto = contenedorService.findByIdDTO(id);
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ContenedorDTO> update(@PathVariable UUID id,
                                                       @Valid @RequestBody ContenedorActualizacionDTO dto) {
        ContenedorDTO actualizado = contenedorService.update(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ContenedorDTO> partialUpdate(@PathVariable UUID id,
                                                              @Valid @RequestBody ContenedorActualizacionParcialDTO dto) {
        ContenedorDTO actualizado = contenedorService.partialUpdate(id, dto);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Object> delete(@PathVariable UUID id) {
        contenedorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<ContenedorDetalleDTO> updateEstado(@PathVariable UUID id, @RequestBody String estadoUpdate) {
        ContenedorDetalleDTO actualizado = contenedorService.updateEstado(id, estadoUpdate);
        return ResponseEntity.ok(actualizado);
    }

    @GetMapping("/pendientes")
    public ResponseEntity<List<ContenedorDTO>> getContenedoresPendientesBySolicitudId(
            @RequestParam(required = false, name = "estado") String estado
    ){
        return ResponseEntity.ok(
                contenedorService.getContenedoresPendientes(estado)
        );
    }

}
