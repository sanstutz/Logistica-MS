package back.depositos.msdepositos.Mappers;

import org.mapstruct.Mapper;

import back.depositos.msdepositos.DTOs.response.ContenedorEnDepositoResponseDTO;
import back.depositos.msdepositos.Models.ContenedorEnDeposito;

@Mapper(componentModel = "spring")
public interface ContenedorEnDepositoMapper {
    ContenedorEnDepositoResponseDTO toResponseDTO(ContenedorEnDeposito entity);
}
