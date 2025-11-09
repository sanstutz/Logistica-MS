package back.rutas.Controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import back.rutas.DTOs.EstadoRuta.EstadoRutaDTO;
import back.rutas.Mappers.EstadoRuta.EstadoRutaMapper;
import back.rutas.Services.EstadoRutaService;
import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("/api/estados-ruta")
public class EstadoRutaController {
    @Autowired
    private EstadoRutaService estadoRutaService;

    @Autowired
    private EstadoRutaMapper estadoRutaMapper;

    @GetMapping("/health-check")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Endpoint escuchando");
    }

    @GetMapping
    public List<EstadoRutaDTO> findAll() {
        return estadoRutaService.findAll().stream()
                .map(estadoRutaMapper::toDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> findById(@PathVariable int id) {
        try {
            EstadoRutaDTO estadoRutaDTO = estadoRutaMapper.toDTO(estadoRutaService.findById(id));
            return ResponseEntity.ok(estadoRutaDTO);
        }
        catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
