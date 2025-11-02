package back.flota.msflota.services;


import back.flota.msflota.models.Camion;
import back.flota.msflota.repositories.CamionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CamionService {
    @Autowired
    private CamionRepository camionRepository;

    public List<Camion> findAll() {
        return camionRepository.findAll();
    }

    public Camion findById(UUID id) {
        return camionRepository.findById(id).orElse(null);
    }

    public Camion save(Camion camion) {
        return camionRepository.save(camion);
    }

    public Camion update(UUID id, Camion camionDetails) {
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
            return camionRepository.save(camion);
        }
        return null;
    }

    public void deleteById(UUID id) {
        camionRepository.deleteById(id);
    }

    public Camion updateEstado(UUID id, Long estadoId) {
        // Falta Implementacion
        return null;
    }
}
