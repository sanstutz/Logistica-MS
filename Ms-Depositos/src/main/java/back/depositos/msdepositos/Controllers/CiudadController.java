package back.depositos.msdepositos.Controllers;

import java.util.List;
import java.util.UUID;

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
import back.depositos.msdepositos.Services.CiudadService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/ciudades")
@RequiredArgsConstructor
public class CiudadController {
    private final CiudadService ciudadService;

    @GetMapping
    public ResponseEntity<List<CiudadResponseDTO>> findAll() {
        return ResponseEntity.ok(ciudadService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CiudadResponseDTO> findById(@PathVariable String id) {
        return ResponseEntity.ok(ciudadService.findById(UUID.fromString(id)));
    }

    @PostMapping
    public ResponseEntity<CiudadResponseDTO> create(@RequestBody CiudadRequestDTO ciudadRequest) {
        return ResponseEntity.ok(ciudadService.save(ciudadRequest));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable String id) {
        ciudadService.deleteById(UUID.fromString(id));
        return ResponseEntity.noContent().build();
    }
}
