package back.rutas.Repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import back.rutas.Models.Tramo;

public interface TramoRepository extends JpaRepository<Tramo, UUID> {
    
}
