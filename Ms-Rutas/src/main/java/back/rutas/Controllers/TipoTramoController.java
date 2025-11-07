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

import back.rutas.DTOs.TipoTramo.TipoTramoDTO;
import back.rutas.Mappers.TipoTramo.TipoTramoMapper;
import back.rutas.Services.TipoTramoService;
import jakarta.persistence.EntityNotFoundException;

@RestController
@RequestMapping("/api/tipos-tramo")
public class TipoTramoController {
    @Autowired
    private TipoTramoService tipoTramoService;

    @Autowired
    private TipoTramoMapper tipoTramoMapper;

    @GetMapping
    public List<TipoTramoDTO> findAll() {
        return tipoTramoService.findAll().stream()
                .map(tipoTramoMapper::toDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public TipoTramoDTO findByID(@PathVariable int id) {
        return tipoTramoMapper.toDTO(tipoTramoService.findById(id));
    }
}
