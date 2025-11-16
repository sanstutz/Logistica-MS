package back.flota.msflota.services;

import back.flota.msflota.DTOs.Tramos.TramoDTO;
import back.flota.msflota.DTOs.camion.CamionSimpleDTO;
import back.flota.msflota.DTOs.transportista.*;
import back.flota.msflota.Mappers.CamionMapper;
import back.flota.msflota.Mappers.TransportistaMapper;
import back.flota.msflota.models.Transportista;
import back.flota.msflota.repositories.TransportistaRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class TransportistaService {
    @Autowired
    private TransportistaRepository transportistaRepository;

    @Autowired
    private RestClient restClientRutas;

    public List<TransportistaDTO> findAll() {
        List<Transportista> transportistas = transportistaRepository.findAll();
        return TransportistaMapper.INSTANCE.transportistaToTransportistaDTO(transportistas);
    }

    public TransportistaDetalleDTO findById(UUID id) {
        Transportista transportista = transportistaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el transportista con el Id: " + id)
        );
        return TransportistaMapper.INSTANCE.transportistaToTransportistaDetalleDTO(transportista);
    }

    public TransportistaDTO save(TransportistaCreateDTO dto) {
        Transportista transportista = TransportistaMapper.INSTANCE.transportistaCreacionDTOToTransportista(dto);
        Transportista savedTransportista = transportistaRepository.save(transportista);
        return TransportistaMapper.INSTANCE.transportistaToTransportistaDTO(savedTransportista);
    }

    public TransportistaDTO partialUpdate(UUID id, TransportistaParcialUpdateDTO transportistaDetails) {
        Transportista transportista = transportistaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el transportista con el Id: " + id)
        );
        if (transportistaDetails.getNombre() != null) {
            transportista.setNombre(transportistaDetails.getNombre());
        }
        if (transportistaDetails.getApellido() != null) {
            transportista.setApellido(transportistaDetails.getApellido());
        }
        if (transportistaDetails.getDni() != null) {
            transportista.setDni(transportistaDetails.getDni());
        }
        if (transportistaDetails.getTelefono() != null) {
            transportista.setTelefono(transportistaDetails.getTelefono());
        }
        if (transportistaDetails.getEmail() != null) {
            transportista.setEmail(transportistaDetails.getEmail());
        }
        Transportista updatedTransportista = transportistaRepository.save(transportista);
        return TransportistaMapper.INSTANCE.transportistaToTransportistaDTO(updatedTransportista);
    }

    public TransportistaDTO update(UUID id, TransportistaUpdateDTO transportistaDetails) {
        Transportista transportista = transportistaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el transportista con el Id: " + id)
        );
        transportista.setNombre(transportistaDetails.getNombre());
        transportista.setApellido(transportistaDetails.getApellido());
        transportista.setDni(transportistaDetails.getDni());
        transportista.setTelefono(transportistaDetails.getTelefono());
        transportista.setEmail(transportistaDetails.getEmail());
        Transportista updatedTransportista = transportistaRepository.save(transportista);
        return TransportistaMapper.INSTANCE.transportistaToTransportistaDTO(updatedTransportista);
    }

    public List<CamionSimpleDTO> getCamionesByTransportistaId(UUID transportistaId) {
        Transportista transportista = transportistaRepository.findById(transportistaId).
        orElseThrow(
                () -> new EntityNotFoundException("No se encontro el transportista con el Id: " + transportistaId)
        );

        return CamionMapper.INSTANCE.camionToCamionSimpleDTO(transportista.getCamiones());
    }


    public List<TramoDTO> getTramosByTransportista(UUID transportistaId) {


        ResponseEntity<List<TramoDTO>> response = restClientRutas
                .get()
                .uri("/api/tramos/transportista/{id}", transportistaId)
                .retrieve()
                .toEntity(new ParameterizedTypeReference<>() {});

        return response.getBody();
    }


    public void updateTramoInicio(UUID transportistaId, UUID tramoId) {
        Map<String, UUID> requestBody = Map.of("id", transportistaId);

        restClientRutas
                .patch()
                .uri("/api/tramos/{id}/inicio", tramoId)
                .body(requestBody)
                .retrieve()
                .toBodilessEntity();
    }

    public void updateTramoFin(UUID transportistaId, UUID tramoId) {
        Map<String, UUID> requestBody = Map.of("id", transportistaId);

        restClientRutas
                .patch()
                .uri("/api/tramos/{id}/fin", tramoId)
                .body(requestBody)
                .retrieve()
                .toBodilessEntity();
    }


    public void deleteById(UUID id) {
        Transportista transportista = transportistaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el transportista con el Id: " + id)
        );
        transportistaRepository.delete(transportista);
    }

    public Transportista findTransportistaById(UUID id) {
        return transportistaRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("No se encontro el transportista con el Id: " + id)
        );
    }
}
