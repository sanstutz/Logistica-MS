package back.rutas.Exceptions;

// se lanza cuando se intenta agregar un tramo que ya existe en la ruta
public class DuplicateTramoException extends RuntimeException {
    public DuplicateTramoException(String message) {
        super(message);
    }
}
