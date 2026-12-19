package backend.Exception;

public final class DomainExceptions {

    private DomainExceptions() {}

    public static class RecursoNoEncontradoException extends RuntimeException {
        public RecursoNoEncontradoException(String message) {
            super(message);
        }
    }

    public static class ReglaNegocioException extends RuntimeException {
        public ReglaNegocioException(String message) {
            super(message);
        }
    }

    public static class ConflictoEstadoException extends RuntimeException {
        public ConflictoEstadoException(String message) {
            super(message);
        }
    }
}