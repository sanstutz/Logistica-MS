package back.rutas.Controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import back.rutas.DTOs.EstadoTramo.EstadoTramoDTO;
import back.rutas.Mappers.EstadoTramo.EstadoTramoMapper;
import back.rutas.Services.EstadoTramoService;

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
    public EstadoTramoDTO findById(@PathVariable int id) {
        return estadoTramoMapper.toDTO(estadoTramoService.findById(id));
    }
}
