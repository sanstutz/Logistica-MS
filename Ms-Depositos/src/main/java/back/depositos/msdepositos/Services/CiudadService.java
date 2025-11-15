package back.depositos.msdepositos.Services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import back.depositos.msdepositos.DTOs.request.CiudadRequestDTO;
import back.depositos.msdepositos.DTOs.response.CiudadResponseDTO;
import back.depositos.msdepositos.Mappers.CiudadMapper;
import back.depositos.msdepositos.Models.Ciudad;
import back.depositos.msdepositos.Repositories.CiudadRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CiudadService {
    private final CiudadRepository ciudadRepository;
    private final CiudadMapper mapper;

    public List<CiudadResponseDTO> findAll() {
        return mapper.toCiudadResponseDTOList(ciudadRepository.findAll());
    }

    // devuelve ciudad para el depositoService
    public Ciudad findById(UUID id) {
        return ciudadRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Ciudad no encontrada"));
    }

    public CiudadResponseDTO save(CiudadRequestDTO ciudadDTO) {
        Ciudad ciudad = mapper.toEntity(ciudadDTO); 
        Ciudad savedCiudad = ciudadRepository.save(ciudad);
        return mapper.toCiudadResponseDTO(savedCiudad);
    }

    public void deleteById(UUID id) {
        if(!ciudadRepository.existsById(id)) {
            throw new EntityNotFoundException("Ciudad no encontrada");
        }
        ciudadRepository.deleteById(id);
    }
}
