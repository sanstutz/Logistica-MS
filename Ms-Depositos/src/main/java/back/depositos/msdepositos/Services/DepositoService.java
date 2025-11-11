package back.depositos.msdepositos.Services;

import back.depositos.msdepositos.DTOs.request.DepositoRequestDTO;
import back.depositos.msdepositos.DTOs.response.DepositoDisponibleDTO;
import back.depositos.msdepositos.DTOs.response.DepositoResponseDTO;
import back.depositos.msdepositos.Exceptions.DepositoNotFoundException;
import back.depositos.msdepositos.Mappers.DepositoMapper;
import back.depositos.msdepositos.Models.Deposito;
import back.depositos.msdepositos.Models.EstadoDeposito;
import back.depositos.msdepositos.Repositories.DepositoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DepositoService {

    private final DepositoRepository depositoRepository;
    private final DepositoMapper depositoMapper;

    @Transactional(readOnly = true)
    public List<DepositoResponseDTO> obtenerTodos(String nombre) {
        List<Deposito> depositos;
        if (nombre != null && !nombre.isEmpty()) {
            return depositoMapper.toResponseDTOList(
                    depositoRepository.findByNombreContainingIgnoreCase(nombre));
        }
        depositos = depositoRepository.findAll();
        return depositoMapper.toResponseDTOList(depositos);
    }


    public DepositoResponseDTO findById(UUID id) {
        Deposito deposito = depositoRepository.findById(id)
                .orElseThrow(() -> new DepositoNotFoundException(id));
        return depositoMapper.toResponseDTO(deposito);
    }

    @Transactional
    public DepositoResponseDTO guardarDeposito(DepositoRequestDTO depositoRequestDTO) {
        Deposito deposito = depositoMapper.toEntity(depositoRequestDTO);
        deposito.setEstado(EstadoDeposito.ACTIVO);
        Deposito depositoGuardado = depositoRepository.save(deposito);
        return depositoMapper.toResponseDTO(depositoGuardado);
    }

    @Transactional
    public DepositoResponseDTO updateDeposito(UUID id, DepositoRequestDTO depositoRequestDTO) {
        Deposito deposito = depositoRepository.findById(id)
                .orElseThrow(() -> new DepositoNotFoundException(id));

        depositoMapper.updateEntityFromDTO(depositoRequestDTO, deposito);
        Deposito depositoActualizado = depositoRepository.save(deposito);
        return depositoMapper.toResponseDTO(depositoActualizado);
    }

    @Transactional
    public void borrarDeposito(UUID id) {
        if (!depositoRepository.existsById(id)) {
            throw new DepositoNotFoundException(id);
        }
        depositoRepository.deleteById(id);
    }

    public List<DepositoDisponibleDTO> getDepositosDisponibles(){
        List<Deposito> depositos = depositoRepository.findByEstado(EstadoDeposito.ACTIVO);
        return depositoMapper.toDisponibleDTO(depositos);
    }
}

