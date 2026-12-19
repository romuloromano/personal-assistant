package br.com.assistant.domain.model;

import java.time.LocalDateTime;
import java.util.Map;

public record Task(
        Long id,
        String title,
        Category category,
        LocalDateTime startTime,
        LocalDateTime endTime,
        boolean completed,
        Map<String, Object> metadata // Ex: {"subtema": "Spring AI", "paginas": 15} ou {"foco": "Listening"}
) {
    public boolean overlapsWith(LocalDateTime otherStart, LocalDateTime otherEnd) {
        return startTime.isBefore(otherEnd) && endTime.isAfter(otherStart);
    }
}