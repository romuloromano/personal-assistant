package br.com.assistant.domain.model;

public record Category(
        Long id,
        String name,      // Ex: "Inglês", "Pós-Graduação", "Java & IA", "Calistenia"
        String colorHex   // Ex: "#10b981" para destacar o badge na UI
) {
}