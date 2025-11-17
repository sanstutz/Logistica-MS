package back.depositos.msdepositos.Services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
    private static final Logger logger = LoggerFactory.getLogger(CiudadService.class);
    
    private final CiudadRepository ciudadRepository;
    private final CiudadMapper mapper;

    public List<CiudadResponseDTO> findAll() {
        logger.info("Obteniendo todas las ciudades");
        List<CiudadResponseDTO> ciudades = mapper.toCiudadResponseDTOList(ciudadRepository.findAll());
        logger.info("Se encontraron {} ciudades", ciudades.size());
        return ciudades;
    }

    // devuelve ciudad para el depositoService
    public Ciudad findById(UUID id) {
        logger.info("Buscando ciudad por ID: {}", id);
        Ciudad ciudad = ciudadRepository.findById(id).orElseThrow(() -> {
            logger.error("Ciudad no encontrada con ID: {}", id);
            return new EntityNotFoundException("Ciudad no encontrada");
        });
        logger.debug("Ciudad encontrada: {}", ciudad.getNombre());
        return ciudad;
    }

    public CiudadResponseDTO save(CiudadRequestDTO ciudadDTO) {
        logger.info("Guardando nueva ciudad: {}", ciudadDTO.getNombre());
        Ciudad ciudad = mapper.toEntity(ciudadDTO); 
        Ciudad savedCiudad = ciudadRepository.save(ciudad);
        logger.info("Ciudad guardada exitosamente con ID: {}", savedCiudad.getId());
        return mapper.toCiudadResponseDTO(savedCiudad);
    }

    public void deleteById(UUID id) {
        logger.info("Eliminando ciudad con ID: {}", id);
        if(!ciudadRepository.existsById(id)) {
            logger.error("Ciudad no encontrada con ID: {}", id);
            throw new EntityNotFoundException("Ciudad no encontrada");
        }
        ciudadRepository.deleteById(id);
        logger.info("Ciudad eliminada exitosamente con ID: {}", id);
    }
}
