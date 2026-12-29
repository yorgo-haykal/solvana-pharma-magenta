package magenta.solvanapharma.exception;

public class AccountAlreadyActivatedException extends RuntimeException {
    public AccountAlreadyActivatedException(Long id) {
        super("Account %d is already activated".formatted(id));
    }
}
