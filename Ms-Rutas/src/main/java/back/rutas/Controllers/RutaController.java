package back.rutas.Controllers;


import back.rutas.DTOs.RutaEstadoPatchDto;
import back.rutas.DTOs.RutaPostDTO;
import back.rutas.Models.EstadoRuta;
import back.rutas.Models.Ruta;
import back.rutas.Services.EstadoRutaService;
import back.rutas.Services.RutaService;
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

    @Autowired
    private EstadoRutaService estadoRutaService;

    @GetMapping("/health-check")
    public ResponseEntity<String> healthChech() {
        return ResponseEntity.ok("Endpoint escuchando");
    }

    @GetMapping
    public List<Ruta> findAll(){
        return rutaService.findAll();
    }

    @GetMapping("/{id}")
    public Ruta findById(@PathVariable String id){
        UUID uuid = UUID.fromString(id);
        return rutaService.findById(uuid);
    }

    @PostMapping
    public ResponseEntity<?> save(@RequestBody RutaPostDTO data) {
        try {
            UUID solicitudID = UUID.fromString(data.solicitudId);
            EstadoRuta estadoEstimado = estadoRutaService.findByNombre("ESTIMADO");
            if (estadoEstimado == null) {
                return ResponseEntity.internalServerError().build();
            }

            Ruta ruta = new Ruta(
                solicitudID,
                estadoEstimado,
                data.direccionOrigen,
                data.direccionDestino,
                data.latitudOrigen,
                data.longitudOrigen,
                data.latitudDestino,
                data.longitudDestino
            );
            return ResponseEntity.status(201).body(rutaService.save(ruta));
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody RutaPostDTO data) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.findById(uuid);
            if (ruta == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No se encontro una ruta con ese id");
            }

            ruta.setSolicitudId(UUID.fromString(data.solicitudId));
            ruta.setDireccionOrigen(data.direccionOrigen);
            ruta.setDireccionDestino(data.direccionDestino);
            ruta.setLatitudOrigen(data.latitudOrigen);
            ruta.setLongitudOrigen(data.longitudOrigen);
            ruta.setLatitudDestino(data.latitudDestino);
            ruta.setLongitudDestino(data.longitudDestino);
            return ResponseEntity.ok(rutaService.save(ruta));
        }
        catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updatePartial(@PathVariable String id, @RequestBody RutaPostDTO data) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.findById(uuid);
            if (ruta == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No se encontro una ruta con ese id");
            }
            
            if (data.solicitudId != null)
                ruta.setSolicitudId(UUID.fromString(data.solicitudId));
            if (data.direccionOrigen != null)
                ruta.setDireccionOrigen(data.direccionOrigen);
            if (data.direccionDestino != null)
                ruta.setDireccionDestino(data.direccionDestino);
            if (data.latitudOrigen != null)
                ruta.setLatitudOrigen(data.latitudOrigen);
            if (data.longitudDestino != null)
                ruta.setLongitudOrigen(data.longitudOrigen);
            if (data.latitudDestino != null)
                ruta.setLatitudDestino(data.latitudDestino);
            if (data.longitudDestino != null)
                ruta.setLongitudDestino(data.longitudDestino);
            return ResponseEntity.ok(rutaService.save(ruta));
        }
        catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> setEstado(@PathVariable String id, @RequestBody RutaEstadoPatchDto data) {
        try {
            UUID uuid = UUID.fromString(id);
            Ruta ruta = rutaService.findById(uuid);
            if (ruta == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No existe ruta con ese id");
            }

            EstadoRuta estado = estadoRutaService.findById(data.id);
            if (estado == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No existe estado con ese id");
            }

            ruta.setEstado(estado);
            return ResponseEntity.ok(rutaService.save(ruta));
        }
        catch (IllegalArgumentException | NullPointerException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable String id) {
        try {
            UUID uuid = UUID.fromString(id);
            rutaService.deleteById(uuid);
        }
        catch (IllegalArgumentException e) {
            // status 400
        }
    }
}
