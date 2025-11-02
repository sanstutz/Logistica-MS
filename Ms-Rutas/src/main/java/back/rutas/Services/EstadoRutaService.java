package back.rutas.Services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import back.rutas.Models.EstadoRuta;
import back.rutas.Repositories.EstadoRutaRepository;

@Service
public class EstadoRutaService {
    @Autowired
    private EstadoRutaRepository estadoRutaRepository;

        public EstadoRuta findById(int id) {
        return estadoRutaRepository.findById(id).orElse(null);
    }

    public EstadoRuta findByNombre(@NonNull String nombre) {
        return estadoRutaRepository.findByNombreIgnoreCase(nombre).orElse(null);
    }

    public List<EstadoRuta> findAll() {
        return estadoRutaRepository.findAll();
    }

    public EstadoRuta save(@NonNull EstadoRuta estado) {
        return estadoRutaRepository.save(estado);
    }

    public void deleteById(int id) {
        estadoRutaRepository.deleteById(id);
    }
}
