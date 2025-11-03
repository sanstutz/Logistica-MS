package back.rutas.Repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import back.rutas.Models.EstadoTramo;

public interface EstadoTramoRepository extends JpaRepository<EstadoTramo, Integer> {
    public Optional<EstadoTramo> findByNombreIgnoreCase(String nombre);
}
