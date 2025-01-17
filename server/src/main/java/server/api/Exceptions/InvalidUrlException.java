package server.api.Exceptions;

public class InvalidUrlException extends RuntimeException {

    //Maybe add URL attribute for collections as it is mentioned in the accessibility
    //Then it can be easily checked with a regex
    /**
     * Exception when URL is invalid.
     * @param message The exception message.
     */
    public InvalidUrlException(String message) {
        super(message);
    }
}
