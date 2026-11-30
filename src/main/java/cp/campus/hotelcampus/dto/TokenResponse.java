package cp.campus.hotelcampus.dto;

public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}
