package model;

import java.time.LocalDateTime;

public record Event(
        long id,
        String title,
        String description,
        String location,
        LocalDateTime startsAt,
        int capacity,
        long whoAuthor
) { }