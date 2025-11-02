package back.rutas.Services;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import back.rutas.Models.Tramo;
import back.rutas.Repositories.TramoRepository;

@Service
public class TramoService {
    @Autowired
    private TramoRepository tramoRepository;

    public List<Tramo> findAll() {
        return tramoRepository.findAll();
    }

    public Tramo findById(@NonNull UUID id) {
        return tramoRepository.findById(id).orElse(null);
    }

    public Tramo save(@NonNull Tramo tramo) {
        return tramoRepository.save(tramo);
    }

    public void deleteById(@NonNull UUID id) {
        tramoRepository.deleteById(id);
    }
}
