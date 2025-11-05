package back.depositos.msdepositos.Services;

import back.depositos.msdepositos.DTOs.request.DepositoRequestDTO;
import back.depositos.msdepositos.DTOs.response.DepositoResponseDTO;
import back.depositos.msdepositos.Mappers.DepositoMapper;
import back.depositos.msdepositos.Models.Deposito;
import back.depositos.msdepositos.Repositories.DepositoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepositoService {
    @Autowired
    private DepositoRepository depositoRepository;

    @Autowired
    private DepositoMapper depositoMapper;

    public List<DepositoResponseDTO> obtenerTodos(String nombre){

        if (nombre != null && !nombre.isEmpty()) {
            Deposito deposito = depositoRepository.findByNombre(nombre);
            return deposito != null ? List.of(depositoMapper.toResponseDTO(deposito)) : List.of();
        }
        List<Deposito> depositos = depositoRepository.findAll();
        return depositoMapper.toResponseDTOList(depositos);
    }

    public DepositoResponseDTO guardarDeposito(DepositoRequestDTO depositoRequestDTO){
        Deposito deposito = depositoMapper.toEntity(depositoRequestDTO);
        Deposito depositoGuardado = depositoRepository.save(deposito);
        return depositoMapper.toResponseDTO(depositoGuardado);
    }

    public void borrarDeposito(Long id){
        depositoRepository.deleteById(id);
    }

    public DepositoResponseDTO findById(Long id){
        Deposito deposito = depositoRepository.findById(id).orElse(null);
        return deposito != null ? depositoMapper.toResponseDTO(deposito) : null;
    }

}
