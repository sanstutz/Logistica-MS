package back.flota.msflota.services;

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

    public List<Transportista> findAll() {
        return transportistaRepository.findAll();
    }

    public Transportista findById(UUID id) {
        return transportistaRepository.findById(id).orElse(null);
    }

    public Transportista save(Transportista transportista) {
        return transportistaRepository.save(transportista);
    }

    public Transportista update(UUID id, Transportista transportistaDetails) {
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
            return transportistaRepository.save(transportista);
        }
        return null;
    }

    public List<Camion> getCamionesByTransportistaId(UUID transportistaId) {
        Transportista transportista = transportistaRepository.findById(transportistaId).orElse(null);
        if (transportista != null) {
            return transportista.getCamiones();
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
