package model;

import java.time.LocalDateTime;

public record Registration(
        long id,
        long userId,
        long eventId,
        LocalDateTime createdAt
) {
}
