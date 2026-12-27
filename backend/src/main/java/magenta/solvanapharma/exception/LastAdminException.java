package magenta.solvanapharma.exception;

public class LastAdminException extends RuntimeException {
    public LastAdminException(Long id) {
        super("Account %d is the last active admin account, cannot deactivate it".formatted(id));
    }
}
