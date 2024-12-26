package server.api.Exceptions;

public class NoteNotFoundException extends RuntimeException {
    /**
     * Custom exception for when a note is not found.
     * @param message The exception message.
     */
    public NoteNotFoundException(String message) {
        super(message);
    }
}
