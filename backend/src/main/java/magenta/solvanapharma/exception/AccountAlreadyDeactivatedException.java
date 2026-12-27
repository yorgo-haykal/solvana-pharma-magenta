package magenta.solvanapharma.exception;

public class AccountAlreadyDeactivatedException extends RuntimeException {
    public AccountAlreadyDeactivatedException(Long id) {
        super("Account %d is already deactivated".formatted(id));
    }
}
