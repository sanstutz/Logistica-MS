package back.depositos.msdepositos.Controllers;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import back.depositos.msdepositos.DTOs.request.CiudadRequestDTO;
import back.depositos.msdepositos.DTOs.response.CiudadResponseDTO;
import back.depositos.msdepositos.Mappers.CiudadMapper;
import back.depositos.msdepositos.Services.CiudadService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ciudades")
@RequiredArgsConstructor
public class CiudadController {
    private static final Logger logger = LoggerFactory.getLogger(CiudadController.class);

    private final CiudadService ciudadService;
    private final CiudadMapper ciudadMapper;

    @GetMapping
    public ResponseEntity<List<CiudadResponseDTO>> findAll() {
        logger.info("GET /ciudades - Obteniendo todas las ciudades");
        List<CiudadResponseDTO> ciudades = ciudadService.findAll();
        logger.info("GET /ciudades - Retornando {} ciudades", ciudades.size());
        return ResponseEntity.ok(ciudades);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CiudadResponseDTO> findById(@PathVariable UUID id) {
        logger.info("GET /ciudades/{} - Obteniendo ciudad por ID", id);
        CiudadResponseDTO ciudad = ciudadMapper.toCiudadResponseDTO(ciudadService.findById(id));
        logger.info("GET /ciudades/{} - Ciudad encontrada exitosamente", id);
        return ResponseEntity.ok(ciudad);
    }

    @PostMapping
    public ResponseEntity<CiudadResponseDTO> create(
            @Valid @RequestBody CiudadRequestDTO ciudadRequest) {
        logger.info("POST /ciudades - Creando nueva ciudad: {}", ciudadRequest.getNombre());
        CiudadResponseDTO ciudadCreada = ciudadService.save(ciudadRequest);
        logger.info("POST /ciudades - Ciudad creada exitosamente con ID: {}", ciudadCreada.getId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ciudadCreada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
        logger.info("DELETE /ciudades/{} - Eliminando ciudad", id);
        ciudadService.deleteById(id);
        logger.info("DELETE /ciudades/{} - Ciudad eliminada exitosamente", id);
        return ResponseEntity.noContent().build();
    }
}
