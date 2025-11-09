package back.depositos.msdepositos.Exceptions;

import java.util.UUID;

public class DepositoNotFoundException extends RuntimeException {

    public DepositoNotFoundException(UUID id) {
        super("Depósito no encontrado con id: " + id);
    }

    public DepositoNotFoundException(String message) {
        super(message);
    }
}

