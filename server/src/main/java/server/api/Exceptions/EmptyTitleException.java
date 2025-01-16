package server.api.Exceptions;

public class EmptyTitleException extends RuntimeException {
    /**
     * Exception when a title is empty.
     * @param message Exception message.
     */
    public EmptyTitleException(String message) {
        super(message);
    }
}
