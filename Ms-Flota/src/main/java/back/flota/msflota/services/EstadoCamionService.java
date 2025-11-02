package back.flota.msflota.services;

import back.flota.msflota.models.EstadoCamion;
import back.flota.msflota.repositories.EstadoCamionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EstadoCamionService {
    @Autowired
    public EstadoCamionRepository estadoCamionRepository;

    public List<EstadoCamion> findAll() {
        return estadoCamionRepository.findAll();
    }

    public EstadoCamion findById(Long id) {
        return estadoCamionRepository.findById(id).orElse(null);
    }

    public EstadoCamion save(EstadoCamion estadoCamion) {
        return estadoCamionRepository.save(estadoCamion);
    }

    public void delete(Long id) {
        estadoCamionRepository.deleteById(id);
    }
}
