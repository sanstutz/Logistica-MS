package back.depositos.msdepositos.Exceptions;

public class DepositoNotFoundException extends RuntimeException {

    public DepositoNotFoundException(Long id) {
        super("Depósito no encontrado con id: " + id);
    }

    public DepositoNotFoundException(String message) {
        super(message);
    }
}

