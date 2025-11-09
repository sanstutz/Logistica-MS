package back.rutas.Exceptions;

// se lanza cuando se quiere iniciar un tramo ya iniciado o finalizar un tramo que no esta en curso
public class IllegalTramoStateException extends RuntimeException {
    public IllegalTramoStateException(String message) {
        super(message);
    }
}
