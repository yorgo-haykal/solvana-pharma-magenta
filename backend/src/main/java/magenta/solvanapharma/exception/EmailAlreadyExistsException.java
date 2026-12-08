package magenta.solvanapharma.exception;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String email) {
        super("Email %s already exists".formatted(email));
    }
}
