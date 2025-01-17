package server.api.Exceptions;

public class ServerUnavailableException extends RuntimeException {
    /**
     * Exception when server is unavailable.
     * @param message The exception message.
     */
    public ServerUnavailableException(String message) {
        super(message);
    }
}
