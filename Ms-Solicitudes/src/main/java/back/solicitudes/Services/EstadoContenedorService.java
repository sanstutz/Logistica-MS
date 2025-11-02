package back.solicitudes.Services;

import back.solicitudes.Models.EstadoContenedor;
import back.solicitudes.Repositories.EstadoContenedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EstadoContenedorService {
    @Autowired
    private EstadoContenedorRepository estadoContenedorRepository;

    public List<EstadoContenedor> findAll() {
        return estadoContenedorRepository.findAll();
    }
    public EstadoContenedor findById(Long id) {
        return estadoContenedorRepository.findById(id).orElse(null);
    }

    public EstadoContenedor save(EstadoContenedor estadoContenedor) {
        return estadoContenedorRepository.save(estadoContenedor);
    }

    public EstadoContenedor update(Long id, EstadoContenedor estadoContenedorDetails) {
        EstadoContenedor estadoContenedor = estadoContenedorRepository.findById(id).orElse(null);
        if (estadoContenedor != null) {
            estadoContenedor.setNombre(estadoContenedorDetails.getNombre());
            return estadoContenedorRepository.save(estadoContenedor);
        }
        return null;
    }

    public void deleteById(Long id) {
        estadoContenedorRepository.deleteById(id);
    }
}
