package back.depositos.msdepositos.Repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import back.depositos.msdepositos.Models.Ciudad;

public interface CiudadRepository extends JpaRepository<Ciudad, UUID>{
    
}
