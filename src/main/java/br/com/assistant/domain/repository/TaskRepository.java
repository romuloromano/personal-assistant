package br.com.assistant.domain.repository;

import br.com.assistant.domain.model.Task;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TaskRepository {
    Task save(Task task);

    List<Task> findByDate(LocalDate date);

    List<Task> findByPeriod(LocalDateTime start, LocalDateTime end);

    Optional<Task> findById(Long id);

    void toggleComplete(Long id);

    void delete(Long id);
}