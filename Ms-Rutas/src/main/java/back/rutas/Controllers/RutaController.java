package back.rutas.Controllers;

import back.rutas.DTOs.Ruta.*;
import back.rutas.DTOs.Tramo.TramoGetDTO;
import back.rutas.Services.RutaService;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/rutas")
public class RutaController {
    @Autowired
    private RutaService rutaService;

    @GetMapping
    public ResponseEntity<List<RutaGetDTO>> findAll() {

        return ResponseEntity.ok(rutaService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<RutaDetalleGetDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(rutaService.findById(id));
    }

    @PostMapping
    public ResponseEntity<RutaGetDTO> save(
            @Valid @RequestBody RutaPostDTO data) {
        return ResponseEntity.ok(rutaService.createRuta(data));

    }

    @PutMapping("/{id}")
    public ResponseEntity<RutaGetDTO> update(@PathVariable UUID id,
                                    @Valid @RequestBody RutaPostDTO data) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(rutaService.update(id, data));

    }

    @PatchMapping("/{id}")
    public ResponseEntity<RutaGetDTO> updatePartial(@PathVariable UUID id,
                                                    @Valid @RequestBody RutaPatchDTO data) {
        return ResponseEntity.ok(rutaService.partialUpdate(id, data));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<RutaGetDTO> setEstado(@PathVariable UUID id,
                                       @RequestBody RutaEstadoDTO data) {
        return ResponseEntity.ok(rutaService.setEstado(id, data));
    }

    @PatchMapping("/seleccion/{id}")
    public ResponseEntity<RutaGetDTO> seleccionarRuta(@PathVariable UUID id) {
        return ResponseEntity.ok(rutaService.seleccionarRuta(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<RutaGetDTO> deleteById(@PathVariable UUID id) {
        rutaService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/tramos")
    public ResponseEntity<List<TramoGetDTO>> findTramosInRutaById(@PathVariable UUID id) {
        return ResponseEntity.ok(rutaService.findTramosInRutaById(id));
    }

    @PostMapping("/rutas-tentativas")
    public ResponseEntity<List<RutaTentativaDTO>> findRutasTentativas(@Valid @RequestBody PostRutasTentativasDTO data) {

        return ResponseEntity.ok(rutaService.generarRutasTentativas(data));
    }

    // al que no saca esto antes de entregar lo echamos del grupo (yo no cuento)
    @DeleteMapping("/borrar-todas")
    public ResponseEntity<Void> deleteAll() {
        rutaService.deletAll();
        return ResponseEntity.noContent().build();
    }
}
