package ascii_art;

/**
 * Custom exception to indicate invalid user input in the ASCII art shell.
 * This is a checked exception and must be declared in method signatures or handled explicitly.
 */
public class InvalidUserInputException extends Exception {

    /**
     * Constructs a new InvalidUserInputException with the specified detail message.
     * @param message the detail message providing information about the exception.
     */
    public InvalidUserInputException(String message) {
        super(message);
    }

    /**
     * Constructs a new InvalidUserInputException with the specified detail message and cause.
     * @param message the detail message providing information about the exception.
     * @param cause the cause of the exception, which can be retrieved later by the getCause() method.
     */
    public InvalidUserInputException(String message, Throwable cause) {
        super(message, cause);
    }
}

