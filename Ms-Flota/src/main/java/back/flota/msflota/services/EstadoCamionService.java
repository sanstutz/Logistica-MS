package back.flota.msflota.services;

import back.flota.msflota.DTOs.estadoCamion.EstadoCamionDTO;
import back.flota.msflota.Mappers.EstadoCamionMapper;
import back.flota.msflota.models.EstadoCamion;
import back.flota.msflota.repositories.EstadoCamionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EstadoCamionService {
    @Autowired
    public EstadoCamionRepository estadoCamionRepository;

    private final EstadoCamionMapper estadoCamionMapper = EstadoCamionMapper.INSTANCE;

    public List<EstadoCamionDTO> findAll() {
        List<EstadoCamion> estadoCamiones = estadoCamionRepository.findAll();
        return estadoCamionMapper.estadoCamionToEstadoCamionDTO(estadoCamiones);
    }

    public EstadoCamionDTO findById(Long id) {
        EstadoCamion estadoCamion = estadoCamionRepository.findById(id).orElse(null);
        if (estadoCamion != null) {
            return estadoCamionMapper.estadoCamionToEstadoCamionDTO(estadoCamion);
        }
        return null;
    }

    public EstadoCamionDTO save(EstadoCamionDTO dto) {
        EstadoCamion estadoCamion = estadoCamionMapper.estadoCamionDTOToEstadoCamion(dto);
        EstadoCamion savedEstadoCamion = estadoCamionRepository.save(estadoCamion);
        return estadoCamionMapper.estadoCamionToEstadoCamionDTO(savedEstadoCamion);
    }

    public void delete(Long id) {
        estadoCamionRepository.deleteById(id);
    }
}
