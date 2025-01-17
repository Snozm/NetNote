package server.api.Exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ControllerAdvice;
import server.api.Response.ErrorResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles EmptyTitleException and returns a structured response.
     * @param ex The exception that was thrown.
     * @return A response entity with the appropriate status and message.
     */
    @ExceptionHandler(EmptyTitleException.class)
    public ResponseEntity<ErrorResponse> handleEmptyTitleException(EmptyTitleException ex) {
        ErrorResponse errorResponse = new ErrorResponse("Bad Request", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handles DuplicateTitleException and returns a structured response.
     * @param ex The exception that was thrown.
     * @return A response entity with the appropriate status and message.
     */
    @ExceptionHandler(DuplicateTitleException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateTitleException(DuplicateTitleException ex) {
        ErrorResponse errorResponse = new ErrorResponse("Conflict", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    /**
     * Handles InvalidUrlException and returns a structured response.
     * @param ex The exception that was thrown.
     * @return A response entity with the appropriate status and message.
     */
    @ExceptionHandler(InvalidUrlException.class)
    public ResponseEntity<ErrorResponse> handleInvalidUrlException(InvalidUrlException ex) {
        ErrorResponse errorResponse = new ErrorResponse("Bad Request", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    /**
     * Handles ServerUnavailableException and returns a structured response.
     * @param ex The exception that was thrown.
     * @return A response entity with the appropriate status and message.
     */
    @ExceptionHandler(ServerUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleServerUnavailableException(
            ServerUnavailableException ex) {
        ErrorResponse errorResponse = new ErrorResponse("Service Unavailable", ex.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errorResponse);
    }
}
