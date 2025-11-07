package back.flota.msflota.services;

import back.flota.msflota.DTOs.camion.CamionSimpleDTO;
import back.flota.msflota.DTOs.transportista.TransportistaCreateDTO;
import back.flota.msflota.DTOs.transportista.TransportistaDTO;
import back.flota.msflota.DTOs.transportista.TransportistaDetalleDTO;
import back.flota.msflota.Mappers.CamionMapper;
import back.flota.msflota.Mappers.TransportistaMapper;
import back.flota.msflota.models.Camion;
import back.flota.msflota.models.Transportista;
import back.flota.msflota.repositories.TransportistaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TransportistaService {
    @Autowired
    private TransportistaRepository transportistaRepository;

    private final TransportistaMapper transportistaMapper = TransportistaMapper.INSTANCE;
    private final CamionMapper camionMapper = CamionMapper.INSTANCE;

    public List<TransportistaDTO> findAll() {
        List<Transportista> transportistas = transportistaRepository.findAll();
        return transportistaMapper.transportistaToTransportistaDTO(transportistas);
    }

    public TransportistaDetalleDTO findById(UUID id) {
        Transportista transportista = transportistaRepository.findById(id).orElse(null);
        if (transportista != null) {
            return transportistaMapper.transportistaToTransportistaDetalleDTO(transportista);
        }
        return null;
    }

    public TransportistaDTO save(TransportistaCreateDTO dto) {
        Transportista transportista = transportistaMapper.transportistaCreacionDTOToTransportista(dto);
        Transportista savedTransportista = transportistaRepository.save(transportista);
        return transportistaMapper.transportistaToTransportistaDTO(savedTransportista);
    }

    public TransportistaDTO update(UUID id, Transportista transportistaDetails) {
        Transportista transportista = transportistaRepository.findById(id).orElse(null);
        if (transportista != null) {
            if (transportistaDetails.getNombre() != null) {
                transportista.setNombre(transportistaDetails.getNombre());
            }
            if (transportistaDetails.getApellido() != null) {
                transportista.setApellido(transportistaDetails.getApellido());
            }
            if (transportistaDetails.getDni() != null) {
                transportista.setDni(transportistaDetails.getDni());
            }
            if (transportistaDetails.getKeycloakId() != null) {
                transportista.setKeycloakId(transportistaDetails.getKeycloakId());
            }
            if (transportistaDetails.getTelefono() != null) {
                transportista.setTelefono(transportistaDetails.getTelefono());
            }
            if (transportistaDetails.getEmail() != null) {
                transportista.setEmail(transportistaDetails.getEmail());
            }
            Transportista updatedTransportista = transportistaRepository.save(transportista);
            return transportistaMapper.transportistaToTransportistaDTO(updatedTransportista);
        }
        return null;
    }

    public List<CamionSimpleDTO> getCamionesByTransportistaId(UUID transportistaId) {
        Transportista transportista = transportistaRepository.findById(transportistaId).orElse(null);
        if (transportista != null) {
            return camionMapper.camionToCamionSimpleDTO(transportista.getCamiones());
        }
        return null;
    }

    public List<Map<String, Object>> getTramosByTransportista(UUID id) {
        // Implementacion de estadisticas segun requerimientos
        return null;
    }

    public void updateTramoInicio(UUID transportistaId, UUID tramoId) {
        // Implementacion de actualizacion de tramo inicio
    }

    public void updateTramoFin(UUID transportistaId, UUID tramoId) {
        // Implementacion de actualizacion de tramo fin
    }


    public void deleteById(UUID id) {
        transportistaRepository.deleteById(id);
    }
}
