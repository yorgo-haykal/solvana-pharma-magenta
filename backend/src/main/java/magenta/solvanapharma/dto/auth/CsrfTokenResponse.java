package magenta.solvanapharma.dto.auth;

public record CsrfTokenResponse(
        String headerName,
        String token
) {
}