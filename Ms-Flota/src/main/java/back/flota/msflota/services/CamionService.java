package back.flota.msflota.services;

import back.flota.msflota.DTOs.camion.CamionCreateDTO;
import back.flota.msflota.DTOs.camion.CamionDTO;
import back.flota.msflota.DTOs.camion.CamionDetalleDTO;
import back.flota.msflota.Mappers.CamionMapper;
import back.flota.msflota.models.Camion;
import back.flota.msflota.models.EstadoCamion;
import back.flota.msflota.models.Transportista;
import back.flota.msflota.repositories.CamionRepository;
import back.flota.msflota.repositories.EstadoCamionRepository;
import back.flota.msflota.repositories.TransportistaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CamionService {
    @Autowired
    private CamionRepository camionRepository;

    @Autowired
    private EstadoCamionRepository estadoCamionRepository;

    @Autowired
    private TransportistaRepository transportistaRepository;

    private final CamionMapper camionMapper = CamionMapper.INSTANCE;

    public List<CamionDTO> findAll() {
        List<Camion> camiones = camionRepository.findAll();
        return camionMapper.camionToCamionDTO(camiones);
    }

    public CamionDetalleDTO findById(UUID id) {
        Camion camion = camionRepository.findById(id).orElse(null);
        if (camion != null) {
            return camionMapper.camionToCamionDetalleDTO(camion);
        }
        return null;
    }

    public CamionDTO save(CamionCreateDTO dto) {
        Camion camion = camionMapper.camionCreacionDTOToCamion(dto);

        // Asignar estado y transportista
        if (dto.getEstadoId() != null) {
            EstadoCamion estado = estadoCamionRepository.findById(dto.getEstadoId()).orElse(null);
            camion.setEstado(estado);
        }

        if (dto.getTransportistaId() != null) {
            Transportista transportista = transportistaRepository.findById(dto.getTransportistaId()).orElse(null);
            camion.setTransportista(transportista);
        }

        Camion savedCamion = camionRepository.save(camion);
        return camionMapper.camionToCamionDTO(savedCamion);
    }

    public CamionDTO update(UUID id, Camion camionDetails) {
        Camion camion = camionRepository.findById(id).orElse(null);
        if (camion != null) {
            if (camionDetails.getDominio() != null) {
                camion.setDominio(camionDetails.getDominio());
            }
            if (camionDetails.getMarca() != null) {
                camion.setMarca(camionDetails.getMarca());
            }
            if (camionDetails.getModelo() != null) {
                camion.setModelo(camionDetails.getModelo());
            }
            if (camionDetails.getCapacidadPeso() != null) {
                camion.setCapacidadPeso(camionDetails.getCapacidadPeso());
            }
            if (camionDetails.getCapacidadVolumen() != null) {
                camion.setCapacidadVolumen(camionDetails.getCapacidadVolumen());
            }
            if (camionDetails.getEstado() != null) {
                camion.setEstado(camionDetails.getEstado());
            }
            if (camionDetails.getTransportista() != null) {
                camion.setTransportista(camionDetails.getTransportista());
            }
            Camion updatedCamion = camionRepository.save(camion);
            return camionMapper.camionToCamionDTO(updatedCamion);
        }
        return null;
    }

    public void deleteById(UUID id) {
        camionRepository.deleteById(id);
    }

    public CamionDTO updateEstado(UUID id, Long estadoId) {
        Camion camion = camionRepository.findById(id).orElse(null);
        if (camion != null && estadoId != null) {
            EstadoCamion estado = estadoCamionRepository.findById(estadoId).orElse(null);
            if (estado != null) {
                camion.setEstado(estado);
                Camion updatedCamion = camionRepository.save(camion);
                return camionMapper.camionToCamionDTO(updatedCamion);
            }
        }
        return null;
    }
}
