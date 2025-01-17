package server.api.Response;

public class ErrorResponse {
    private String error;
    private String message;

    /**
     * Constructor for error response.
     * @param error The error response error.
     * @param message The error response message
     */
    public ErrorResponse(String error, String message) {
        this.error = error;
        this.message = message;
    }

    /**
     * Getter for the error.
     * @return The error.
     */
    public String getError() {
        return error;
    }

    /**
     * Setter for the error.
     * @param error The error.
     */
    public void setError(String error) {
        this.error = error;
    }

    /**
     * Getter for the message.
     * @return The message.
     */
    public String getMessage() {
        return message;
    }

    /**
     * Setter for the message.
     * @param message The message.
     */
    public void setMessage(String message) {
        this.message = message;
    }
}