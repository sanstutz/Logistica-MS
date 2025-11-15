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

import back.depositos.msdepositos.DTOs.request.CiudadRequestDTO;
import back.depositos.msdepositos.DTOs.response.CiudadResponseDTO;
import back.depositos.msdepositos.Mappers.CiudadMapper;
import back.depositos.msdepositos.Services.CiudadService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ciudades")
@RequiredArgsConstructor
public class CiudadController {
    private final CiudadService ciudadService;
    private final CiudadMapper ciudadMapper;

    @GetMapping
    public ResponseEntity<List<CiudadResponseDTO>> findAll() {

        return ResponseEntity.ok(ciudadService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CiudadResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(ciudadMapper.toCiudadResponseDTO(ciudadService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<CiudadResponseDTO> create(
            @Valid @RequestBody CiudadRequestDTO ciudadRequest) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ciudadService.save(ciudadRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable UUID id) {
        ciudadService.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
