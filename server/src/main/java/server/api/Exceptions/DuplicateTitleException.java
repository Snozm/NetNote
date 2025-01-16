package server.api.Exceptions;

public class DuplicateTitleException extends RuntimeException {
    /**
     * Exception when a title is duplicate.
     * @param message The exception message.
     */
    public DuplicateTitleException(String message) {
        super(message);
    }
}
