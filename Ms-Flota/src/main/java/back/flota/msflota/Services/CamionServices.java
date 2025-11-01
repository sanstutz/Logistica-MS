package back.flota.msflota.Services;

import back.flota.msflota.Models.Camion;
import back.flota.msflota.Repositories.CamionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CamionServices {
    @Autowired
    private CamionRepository camionRepository;

    public List<Camion> findAll() {
        return camionRepository.findAll();
    }

    public Camion findById(long id) {
        return camionRepository.findById(id).orElse(null);
    }

    public Camion save(Camion camion) {
        return camionRepository.save(camion);
    }

    public void deleteById(long id) {
        camionRepository.deleteById(id);
    }
}
