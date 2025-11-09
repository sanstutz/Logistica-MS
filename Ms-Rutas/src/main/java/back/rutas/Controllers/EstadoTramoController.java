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

import back.rutas.DTOs.EstadoTramo.EstadoTramoDTO;
import back.rutas.Mappers.EstadoTramo.EstadoTramoMapper;
import back.rutas.Services.EstadoTramoService;
import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("/api/estados-tramo")
public class EstadoTramoController {
    @Autowired
    private EstadoTramoService estadoTramoService;

    @Autowired
    private EstadoTramoMapper estadoTramoMapper;

    @GetMapping
    public List<EstadoTramoDTO> findAll() {
        return estadoTramoService.findAll().stream()
                .map(estadoTramoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<EstadoTramoDTO> findById(@PathVariable int id) {
        try {
            EstadoTramoDTO estadoTramoDTO = estadoTramoMapper.toDTO(estadoTramoService.findById(id));
            return ResponseEntity.ok(estadoTramoDTO);
        }
        catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
