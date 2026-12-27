package kw.kng.router.dto;

public record RouterResponseRecord(
        CategoryEnum routedTo,
        String reason,
        String answer
) {
}
