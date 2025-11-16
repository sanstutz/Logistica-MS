package back.depositos.msdepositos.Repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import back.depositos.msdepositos.Models.ContenedorEnDeposito;

public interface ContenedorRepository extends JpaRepository<ContenedorEnDeposito, UUID> {
    @Modifying
    @Transactional
    void deleteByContenedorId(UUID contenedorId);
}
