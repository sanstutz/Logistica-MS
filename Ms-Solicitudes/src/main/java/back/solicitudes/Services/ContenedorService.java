package back.solicitudes.Services;

import back.solicitudes.Models.Contenedor;
import back.solicitudes.Repositories.ContenedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ContenedorService {

    @Autowired
    private ContenedorRepository contenedorRepository;

    public List<Contenedor> findAll() {
        return contenedorRepository.findAll();
    }

    public Contenedor findById(UUID id) {
        return contenedorRepository.findById(id).orElse(null);
    }

    public Contenedor save(Contenedor contenedor) {
        return contenedorRepository.save(contenedor);
    }

    public Contenedor update(UUID id, Contenedor contenedorDetails) {
        Contenedor contenedor = contenedorRepository.findById(id).orElse(null);
        if (contenedor != null) {
            contenedor.setIdentificadorUnico(contenedorDetails.getIdentificadorUnico());
            contenedor.setPeso(contenedorDetails.getPeso());
            contenedor.setVolumen(contenedorDetails.getVolumen());
            contenedor.setEstado(contenedorDetails.getEstado());
            return contenedorRepository.save(contenedor);
        }
        return null;
    }

    public Contenedor partialUpdate(UUID id, Contenedor contenedorDetails) {
        Contenedor contenedor = contenedorRepository.findById(id).orElse(null);
        if (contenedor != null) {
            if (contenedorDetails.getIdentificadorUnico() != null) {
                contenedor.setIdentificadorUnico(contenedorDetails.getIdentificadorUnico());
            }
            if (contenedorDetails.getPeso() != null) {
                contenedor.setPeso(contenedorDetails.getPeso());
            }
            if (contenedorDetails.getVolumen() != null) {
                contenedor.setVolumen(contenedorDetails.getVolumen());
            }
            if (contenedorDetails.getEstado() != null) {
                contenedor.setEstado(contenedorDetails.getEstado());
            }
            return contenedorRepository.save(contenedor);
        }
        return null;
    }

    public void delete(UUID id) {
        contenedorRepository.deleteById(id);
    }

}
