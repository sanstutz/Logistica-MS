package back.depositos.msdepositos.Services;

import back.depositos.msdepositos.Models.Deposito;
import back.depositos.msdepositos.Repositories.DepositoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepositoService {
    @Autowired
    private DepositoRepository depositoRepository;

    public List<Deposito> obtenerTodos(String nombre){

        if (nombre != null && !nombre.isEmpty()) {
            Deposito deposito = depositoRepository.findByNombre(nombre);
            return deposito != null ? List.of(deposito) : List.of();
        }
        return depositoRepository.findAll();
    }

    public Deposito guardarDeposito(Deposito deposito){

        return depositoRepository.save(deposito);
    }

    public void borrarDeposito(Long id){

        depositoRepository.deleteById(id);
    }

    public Deposito findById(Long id){

        return depositoRepository.findById(id).orElse(null);
    }

}
