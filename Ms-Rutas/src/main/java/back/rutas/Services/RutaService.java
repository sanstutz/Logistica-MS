package back.rutas.Services;

import back.rutas.Models.Ruta;
import back.rutas.Repositories.RutaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RutaService {
    @Autowired
    private RutaRepository rutaRepository;

    public List<Ruta> findAll() {
        return rutaRepository.findAll();
    }

    public Ruta findById(Long id) {
        return rutaRepository.findById(id).orElse(null);
    }

    public Ruta save(Ruta ruta) {
        return rutaRepository.save(ruta);
    }

    public void deleteById(Long id) {
        rutaRepository.deleteById(id);
    }


}
