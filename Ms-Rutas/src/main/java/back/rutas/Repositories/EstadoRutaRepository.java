package back.rutas.Repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import back.rutas.Models.EstadoRuta;

public interface EstadoRutaRepository extends JpaRepository<EstadoRuta, Integer> {
    public Optional<EstadoRuta> findByNombreIgnoreCase(String nombre);
}
